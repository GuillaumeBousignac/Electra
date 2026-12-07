package com.electra.mod.blockentity;

import com.electra.mod.block.RedstoneConverterBlock;
import com.electra.mod.config.ElectraConfig;
import com.electra.mod.energy.EnergySignals;
import com.electra.mod.setup.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Convertisseur dans les deux sens (accroupi + clic droit pour changer, voir RedstoneConverterBlock#FROM_REDSTONE).
 *
 * - Énergie → redstone : met le bloc à l'état POWERED tant qu'un câble adjacent appartient à un réseau alimenté.
 *   L'état du bloc porte l'information : signal redstone, texture allumée et lumière.
 * - Redstone → énergie : POWERED tant que le bloc reçoit un signal redstone. Il se comporte alors comme une
 *   source de courant très faible (config redstoneConverterSignalRate FE/tick par face raccordée) : assez pour
 *   être lu comme un signal par les portes, pas pour faire tourner des machines. Il ne stocke rien.
 */
public class RedstoneConverterBlockEntity extends BlockEntity {

    private final IEnergyStorage signalSource = new SignalSource();

    public RedstoneConverterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REDSTONE_CONVERTER_BE.get(), pos, state);
    }

    public void tick() {
        if (level == null || level.isClientSide()) return;

        BlockState state = getBlockState();
        boolean active;
        if (state.getValue(RedstoneConverterBlock.FROM_REDSTONE)) {
            active = level.hasNeighborSignal(worldPosition);
        } else {
            // Allumé tant qu'un câble voisin reçoit du courant d'une source (et non plus tant qu'il en stocke) :
            // le signal redstone suit ainsi les portes logiques sans attendre que les câbles se vident.
            active = false;
            for (Direction dir : Direction.values()) {
                if (level.getBlockEntity(worldPosition.relative(dir)) instanceof WireBlockEntity
                        && EnergySignals.isPowered(level, worldPosition, dir)) {
                    active = true;
                    break;
                }
            }
        }

        if (state.getValue(RedstoneConverterBlock.POWERED) != active) {
            // UPDATE_ALL prévient les voisins (redstone) et le client (texture)
            level.setBlock(worldPosition, state.setValue(RedstoneConverterBlock.POWERED, active), Block.UPDATE_ALL);
        }
    }

    public int getRedstoneSignal() {
        BlockState state = getBlockState();
        return !state.getValue(RedstoneConverterBlock.FROM_REDSTONE) && state.getValue(RedstoneConverterBlock.POWERED) ? 15 : 0;
    }

    /** Capacité FE : seulement dans le sens redstone → énergie (sinon les câbles ne s'y raccordent pas). */
    @Nullable
    public IEnergyStorage getEnergyStorage() {
        return getBlockState().getValue(RedstoneConverterBlock.FROM_REDSTONE) ? signalSource : null;
    }

    /** Source de courant faible : rien en réserve, un petit débit par appel tant que le signal redstone est reçu. */
    private final class SignalSource implements IEnergyStorage {
        private int available() {
            BlockState state = getBlockState();
            boolean on = state.getValue(RedstoneConverterBlock.FROM_REDSTONE) && state.getValue(RedstoneConverterBlock.POWERED);
            return on ? ElectraConfig.CONVERTER_SIGNAL_RATE.get() : 0;
        }

        @Override public int receiveEnergy(int maxReceive, boolean simulate) { return 0; }
        @Override public int extractEnergy(int maxExtract, boolean simulate) { return Math.min(Math.max(0, maxExtract), available()); }
        @Override public int getEnergyStored()    { return available(); }
        @Override public int getMaxEnergyStored() { return ElectraConfig.CONVERTER_SIGNAL_RATE.get(); }
        @Override public boolean canExtract()     { return true; }
        @Override public boolean canReceive()     { return false; }
    }
}
