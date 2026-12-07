package com.electra.mod.blockentity;

import com.electra.mod.block.GateType;
import com.electra.mod.block.LogicGateBlock;
import com.electra.mod.config.ElectraConfig;
import com.electra.mod.energy.EnergySignals;
import com.electra.mod.energy.ModEnergyStorage;
import com.electra.mod.setup.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Logique d'une porte (ou d'un interrupteur) au FE.
 *
 * À chaque tick :
 * 1. lit ses entrées : une entrée est active si du courant y arrive (EnergySignals#isPowered) ;
 * 2. calcule la sortie (GateType#evaluate), sans la publier (voir « Évaluation en deux phases ») ;
 * 3. en fin de tick, la sortie est publiée avec celle de toutes les autres portes, puis tant qu'elle
 *    est active le réseau aval peut puiser dans la petite réserve de la porte.
 *
 * Une porte dont la sortie change plus de GATE_OVERHEAT_MAX_TOGGLES fois par GATE_OVERHEAT_WINDOW_TICKS
 * surchauffe : sortie coupée GATE_OVERHEAT_COOLDOWN_TICKS ticks, avec de la fumée (boucle sur sa propre entrée).
 *
 * La réserve se remplit par les faces d'alimentation : les entrées pour AND / OR / XOR,
 * l'arrière pour toutes les autres (NOT, NAND, NOR, XNOR, bascule, compteur, temporisateur,
 * interrupteur, horloge). Chaque porte ajoute un tick de délai, comme un répéteur.
 */
public class LogicGateBlockEntity extends BlockEntity {

    /**
     * Portes actives par dimension, triées par position : l'ordre de traitement ne dépend ni de
     * l'ordre de chargement des tronçons ni de celui de la liste des entités de bloc.
     */
    private static final Map<ResourceKey<Level>, ConcurrentSkipListSet<LogicGateBlockEntity>> ACTIVE = new ConcurrentHashMap<>();

    private static ConcurrentSkipListSet<LogicGateBlockEntity> gatesOf(ResourceKey<Level> dimension) {
        return ACTIVE.computeIfAbsent(dimension, key ->
                new ConcurrentSkipListSet<>(Comparator.comparingLong((LogicGateBlockEntity gate) -> gate.getBlockPos().asLong())));
    }

    private enum Role { NONE, OUTPUT, SIGNAL, POWER }

    private final ModEnergyStorage buffer = new ModEnergyStorage(
            ElectraConfig.GATE_BUFFER.get(), 0, 0, this::setChanged);

    /** FE reçus ce tick par face (index Direction#get3DDataValue), pour plafonner le débit. */
    private final int[] receivedThisTick = new int[6];
    private int extractedThisTick = 0;
    /** Sortie publiée : seule valeur visible des voisins et des réseaux (voir publish). */
    private boolean outputActive = false;
    /** Sortie calculée ce tick, publiée en fin de tick pour toutes les portes en même temps. */
    private boolean pendingOutput = false;

    // Protection contre l'oscillation : « chaleur » (un changement de sortie en ajoute, chaque tick en retire)
    private int heat = 0;
    private int overheatTicks = 0;

    // Horloge : phase en cours et ticks écoulés dans cette phase
    private boolean clockPhaseOn = true;
    private int clockTimer = 0;

    // Bascule SR : état mémorisé
    private boolean latched = false;

    // Compteur : impulsions comptées, seuil, et état précédent de l'entrée A (détection du front montant)
    private static final int[] COUNTER_TARGETS = {2, 3, 4, 5, 8, 10, 16, 32};
    private int counterValue = 0;
    private int counterTarget = COUNTER_TARGETS[0];
    private boolean previousA = false;

    // Temporisateur : historique de l'entrée A, un bit par tick (128 ticks, le retard maximal est de 80)
    private static final int HISTORY_SIZE = 128;
    private final long[] history = new long[HISTORY_SIZE / 64];
    private int historyIndex = 0;

    private final IEnergyStorage[] sideStorages = new IEnergyStorage[6];

    public LogicGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOGIC_GATE_BE.get(), pos, state);
        for (Direction side : Direction.values()) sideStorages[side.get3DDataValue()] = new SideStorage(side);
    }

    // ── Rôle des faces ─────────────────────────────────────────────────────

    private GateType type() {
        return ((LogicGateBlock) getBlockState().getBlock()).getType();
    }

    private Role roleOf(Direction side) {
        Direction facing = getBlockState().getValue(LogicGateBlock.FACING);
        GateType type = type();
        if (side == facing) return Role.OUTPUT;
        boolean isInput = (type.hasInputs() && side == LogicGateBlock.inputA(facing))
                || (type.hasInputB() && side == LogicGateBlock.inputB(facing));
        if (isInput) return type.inputsCarryPower() ? Role.POWER : Role.SIGNAL;
        if (type.hasPowerSide() && side == LogicGateBlock.powerSide(facing)) return Role.POWER;
        return Role.NONE;
    }

    /**
     * Capacité FE exposée sur une face : null sur les faces non raccordables (les câbles ne s'y
     * connectent pas). Sans face (Jade, mesureur) : lecture seule de la réserve.
     */
    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (side == null) return new ReadOnly();
        return roleOf(side) == Role.NONE ? null : sideStorages[side.get3DDataValue()];
    }

    // ── Tick ───────────────────────────────────────────────────────────────

    public void tick() {
        if (level == null || level.isClientSide()) return;

        BlockState state = getBlockState();
        Direction facing = state.getValue(LogicGateBlock.FACING);
        GateType type = type();

        boolean a = type.hasInputs() && EnergySignals.isPowered(level, worldPosition, LogicGateBlock.inputA(facing));
        boolean b = type.hasInputB() && EnergySignals.isPowered(level, worldPosition, LogicGateBlock.inputB(facing));
        boolean logic;
        if (type == GateType.SWITCH) logic = type.evaluate(state.getValue(LogicGateBlock.ON), false);
        else if (type == GateType.LATCH) {
            boolean before = latched;
            if (b) latched = false;          // la remise à zéro l'emporte sur l'armement
            else if (a) latched = true;
            if (latched != before) setChanged();
            logic = latched;
        }
        else if (type == GateType.COUNTER) {
            int before = counterValue;
            if (b) counterValue = 0;
            else if (a && !previousA) counterValue = Math.min(counterValue + 1, counterTarget);   // front montant
            previousA = a;
            if (counterValue != before) setChanged();
            logic = counterValue >= counterTarget;
        }
        else if (type == GateType.TIMER) {
            int delayTicks = LogicGateBlock.clockPhaseTicks(state.getValue(LogicGateBlock.DELAY));
            setHistoryBit(historyIndex, a);
            logic = getHistoryBit(Math.floorMod(historyIndex - delayTicks, HISTORY_SIZE));
            historyIndex = (historyIndex + 1) % HISTORY_SIZE;
            if (a != previousA) {            // on ne marque la sauvegarde qu'aux changements d'entrée
                previousA = a;
                setChanged();
            }
        }
        else if (type == GateType.CLOCK) {
            if (++clockTimer >= LogicGateBlock.clockPhaseTicks(state.getValue(LogicGateBlock.DELAY))) {
                clockTimer = 0;
                clockPhaseOn = !clockPhaseOn;
                setChanged();
            }
            logic = type.evaluate(clockPhaseOn, false);
        }
        else logic = type.evaluate(a, b);
        pendingOutput = logic;      // publiée par publish(), pas ici : toutes les portes lisent le même état
        boolean outputLit = logic && buffer.getEnergyStored() > 0 && overheatTicks == 0;

        // Voyants (client seulement : pas de mise à jour des voisins)
        BlockState shown = state.setValue(LogicGateBlock.INPUT_A, a)
                .setValue(LogicGateBlock.INPUT_B, b)
                .setValue(LogicGateBlock.OUTPUT, outputLit);
        if (shown != state) level.setBlock(worldPosition, shown, Block.UPDATE_CLIENTS);
    }

    // ── Évaluation en deux phases ──────────────────────────────────────────
    //
    // Chaque tick :
    //  1. phase de lecture : chaque porte lit ses entrées et calcule sa sortie (tick) ; rien de ce
    //     qu'une porte voit ne change pendant cette phase, donc l'ordre des portes n'a aucun effet ;
    //  2. publication (publishAll, avant les réseaux) : toutes les sorties sont publiées ensemble,
    //     la protection contre l'oscillation s'applique et les portes puisent leur énergie directe ;
    //  3. les réseaux distribuent l'énergie ;
    //  4. fin de tick (endTickAll) : les compteurs de débit repartent de zéro.
    // Chaque porte ajoute donc exactement un tick de délai, quel que soit l'ordre de chargement.

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            pendingOutput = outputActive;
            gatesOf(serverLevel.dimension()).add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide()) {
            ConcurrentSkipListSet<LogicGateBlockEntity> gates = ACTIVE.get(level.dimension());
            if (gates != null) gates.remove(this);
        }
    }

    /** Phase de publication : à appeler après le tick des entités de bloc, avant celui des réseaux. */
    public static void publishAll(ServerLevel level) {
        ConcurrentSkipListSet<LogicGateBlockEntity> gates = ACTIVE.get(level.dimension());
        if (gates == null) return;
        for (LogicGateBlockEntity gate : gates) gate.publish(level);
    }

    /** Fin de tick : à appeler après le tick des réseaux. */
    public static void endTickAll(ServerLevel level) {
        ConcurrentSkipListSet<LogicGateBlockEntity> gates = ACTIVE.get(level.dimension());
        if (gates == null) return;
        for (LogicGateBlockEntity gate : gates) {
            Arrays.fill(gate.receivedThisTick, 0);
            gate.extractedThisTick = 0;
        }
    }

    /** Vide le registre (arrêt du serveur). */
    public static void clearAll() {
        ACTIVE.clear();
    }

    private void publish(ServerLevel serverLevel) {
        // Faces d'alimentation raccordées directement à une machine (sans câble) : on puise nous-mêmes
        int rate = ElectraConfig.GATE_TRANSFER_RATE.get();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (roleOf(side) != Role.POWER) continue;
            int room = buffer.getMaxEnergyStored() - buffer.getEnergyStored();
            int pulled = EnergySignals.pullDirect(serverLevel, worldPosition, side, Math.min(rate, room));
            if (pulled > 0) {
                buffer.insertInternal(pulled);
                receivedThisTick[side.get3DDataValue()] += pulled;
            }
        }

        if (overheatTicks > 0) {
            // Coupée : sortie éteinte, un peu de fumée, puis redémarrage
            overheatTicks--;
            heat = 0;
            pendingOutput = false;
            outputActive = false;
            if (overheatTicks % 10 == 0) smoke(serverLevel, 2);
            setChanged();
            return;
        }

        if (ElectraConfig.GATE_OVERHEAT_ENABLED.get()) {
            int maxToggles = ElectraConfig.GATE_OVERHEAT_MAX_TOGGLES.get();
            int window = ElectraConfig.GATE_OVERHEAT_WINDOW_TICKS.get();
            heat = Math.max(0, heat - maxToggles);                    // chaque tick refroidit un peu
            if (pendingOutput != outputActive) heat += window;        // chaque changement de sortie chauffe
            if (heat > maxToggles * window) {
                overheatTicks = ElectraConfig.GATE_OVERHEAT_COOLDOWN_TICKS.get();
                heat = 0;
                pendingOutput = false;
                outputActive = false;
                serverLevel.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1.4f);
                smoke(serverLevel, 8);
                setChanged();
                return;
            }
        }
        outputActive = pendingOutput;
    }

    private void smoke(ServerLevel serverLevel, int count) {
        serverLevel.sendParticles(ParticleTypes.SMOKE,
                worldPosition.getX() + 0.5, worldPosition.getY() + 0.9, worldPosition.getZ() + 0.5,
                count, 0.15, 0.1, 0.15, 0.01);
    }

    // ── Compteur et temporisateur ──────────────────────────────────────────

    /** Passe au seuil suivant du compteur, remet le compte à zéro et renvoie le nouveau seuil. */
    public int cycleCounterTarget() {
        int next = COUNTER_TARGETS[0];
        for (int i = 0; i < COUNTER_TARGETS.length; i++) {
            if (COUNTER_TARGETS[i] == counterTarget) {
                next = COUNTER_TARGETS[(i + 1) % COUNTER_TARGETS.length];
                break;
            }
        }
        counterTarget = next;
        counterValue = 0;
        setChanged();
        return counterTarget;
    }

    private boolean getHistoryBit(int index) {
        return (history[index >> 6] >>> (index & 63) & 1L) != 0;
    }

    private void setHistoryBit(int index, boolean value) {
        long mask = 1L << (index & 63);
        if (value) history[index >> 6] |= mask;
        else history[index >> 6] &= ~mask;
    }

    // ── Capacités par face ─────────────────────────────────────────────────

    private final class SideStorage implements IEnergyStorage {
        private final Direction side;

        SideStorage(Direction side) { this.side = side; }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (roleOf(side) != Role.POWER) return 0;      // les entrées de signal ne consomment rien
            int index = side.get3DDataValue();
            int room = buffer.getMaxEnergyStored() - buffer.getEnergyStored();
            int accepted = Math.min(maxReceive, Math.min(room, ElectraConfig.GATE_TRANSFER_RATE.get() - receivedThisTick[index]));
            if (accepted <= 0) return 0;
            if (!simulate) {
                buffer.insertInternal(accepted);
                receivedThisTick[index] += accepted;
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (roleOf(side) != Role.OUTPUT || !outputActive) return 0;
            int available = Math.min(buffer.getEnergyStored(), ElectraConfig.GATE_TRANSFER_RATE.get() - extractedThisTick);
            int extracted = Math.min(maxExtract, available);
            if (extracted <= 0) return 0;
            if (!simulate) {
                buffer.extractInternal(extracted);
                extractedThisTick += extracted;
            }
            return extracted;
        }

        @Override public int getEnergyStored()    { return buffer.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { return buffer.getMaxEnergyStored(); }
        @Override public boolean canExtract()     { return roleOf(side) == Role.OUTPUT; }
        @Override public boolean canReceive()     { Role r = roleOf(side); return r == Role.POWER || r == Role.SIGNAL; }
    }

    private final class ReadOnly implements IEnergyStorage {
        @Override public int receiveEnergy(int maxReceive, boolean simulate) { return 0; }
        @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
        @Override public int getEnergyStored()    { return buffer.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { return buffer.getMaxEnergyStored(); }
        @Override public boolean canExtract()     { return false; }
        @Override public boolean canReceive()     { return false; }
    }

    // ── Sauvegarde ─────────────────────────────────────────────────────────

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("energy", buffer.getEnergyStored());
        tag.putBoolean("output", outputActive);
        tag.putBoolean("clockPhaseOn", clockPhaseOn);
        tag.putInt("clockTimer", clockTimer);
        tag.putBoolean("latched", latched);
        tag.putInt("counterValue", counterValue);
        tag.putInt("counterTarget", counterTarget);
        tag.putBoolean("previousA", previousA);
        tag.putLongArray("history", history);
        tag.putInt("historyIndex", historyIndex);
        tag.putInt("heat", heat);
        tag.putInt("overheatTicks", overheatTicks);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        buffer.setEnergy(tag.getInt("energy"));
        outputActive = tag.getBoolean("output");
        clockPhaseOn = !tag.contains("clockPhaseOn") || tag.getBoolean("clockPhaseOn");
        clockTimer = tag.getInt("clockTimer");
        latched = tag.getBoolean("latched");
        counterValue = tag.getInt("counterValue");
        counterTarget = tag.contains("counterTarget") ? tag.getInt("counterTarget") : COUNTER_TARGETS[0];
        previousA = tag.getBoolean("previousA");
        long[] saved = tag.getLongArray("history");
        for (int i = 0; i < history.length; i++) history[i] = i < saved.length ? saved[i] : 0L;
        historyIndex = Math.floorMod(tag.getInt("historyIndex"), HISTORY_SIZE);
        heat = tag.getInt("heat");
        overheatTicks = tag.getInt("overheatTicks");
        pendingOutput = outputActive;
    }
}
