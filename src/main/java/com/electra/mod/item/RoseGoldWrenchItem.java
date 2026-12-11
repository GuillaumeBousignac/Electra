package com.electra.mod.item;

import com.electra.mod.block.ElectricLampBlock;
import com.electra.mod.block.LogicGateBlock;
import com.electra.mod.block.WireBlock;
import com.electra.mod.blockentity.ElectricLampBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Clé en or rose : incassable, sans réserve d'énergie. Trois modes, choisis par le menu radial :
 * <ul>
 *   <li>Configuration : clic droit sur une porte logique ou une lampe pour la régler ;</li>
 *   <li>Pince coupante isolée : protège des chocs quand on pose ou retire un câble nu sous tension ;</li>
 *   <li>Lecture : affiche le FE de tout bloc compatible visé (Electra ou autre mod).</li>
 * </ul>
 * Les clics à mains nues sur les portes et le convertisseur redstone continuent de fonctionner.
 */
public class RoseGoldWrenchItem extends Item implements RadialModeItem {

    public static final int MODE_CONFIGURE = 0;
    public static final int MODE_CUTTER = 1;
    public static final int MODE_READER = 2;

    /** Portée de la lecture du FE, en blocs. */
    private static final double READ_RANGE = 20.0;

    private List<RadialMode> modes;

    public RoseGoldWrenchItem(Properties properties) {
        super(properties);
    }

    @Override
    public List<RadialMode> getModes() {
        // Icônes provisoires (objets vanilla) : à remplacer par des icônes maison
        if (modes == null) {
            modes = List.of(
                    new RadialMode(Component.translatable("mode.electra.wrench.configure"), new ItemStack(Items.REPEATER), false),
                    new RadialMode(Component.translatable("mode.electra.wrench.cutter"), new ItemStack(Items.SHEARS), false),
                    new RadialMode(Component.translatable("mode.electra.wrench.reader"), new ItemStack(Items.SPYGLASS), false));
        }
        return modes;
    }

    /** Vrai si le joueur tient une clé en mode pince coupante (dans l'une ou l'autre main). */
    public static boolean isCutterActive(Player player) {
        for (ItemStack stack : List.of(player.getMainHandItem(), player.getOffhandItem())) {
            if (stack.getItem() instanceof RoseGoldWrenchItem wrench && wrench.getMode(stack) == MODE_CUTTER) return true;
        }
        return false;
    }

    // ── Casse instantanée des câbles et des portes logiques (quel que soit le mode) ──

    private static boolean breaksInstantly(BlockState state) {
        return state.getBlock() instanceof WireBlock || state.getBlock() instanceof LogicGateBlock;
    }

    @Override
    public float getDestroySpeed(@NotNull ItemStack stack, @NotNull BlockState state) {
        // Assez rapide pour casser d'un coup, même sans « bon outil » (dureté 1 à 1,5)
        return breaksInstantly(state) ? 1000.0f : super.getDestroySpeed(stack, state);
    }

    /** Le bloc lâche son objet même s'il demande normalement un outil. */
    @Override
    public boolean isCorrectToolForDrops(@NotNull ItemStack stack, @NotNull BlockState state) {
        return breaksInstantly(state) || super.isCorrectToolForDrops(stack, state);
    }

    // ── Mode configuration ─────────────────────────────────────────────────

    /**
     * Appelé avant l'interaction du bloc (des deux côtés). Une réponse PASS laisse le bloc réagir
     * normalement, comme le clic à main nue sur l'interrupteur.
     */
    @Override
    public @NotNull InteractionResult onItemUseFirst(@NotNull ItemStack stack, @NotNull UseOnContext context) {
        if (getMode(stack) != MODE_CONFIGURE) return InteractionResult.PASS;
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (state.getBlock() instanceof LogicGateBlock gate) {
            return gate.configureWithWrench(state, level, pos, player);
        }
        if (state.getBlock() instanceof ElectricLampBlock lamp
                && level.getBlockEntity(pos) instanceof ElectricLampBlockEntity) {
            return lamp.configureWithWrench(level, pos, player);
        }
        return InteractionResult.PASS;
    }

    // ── Mode lecture : le FE du bloc visé s'affiche au-dessus de la barre d'objets ──

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity,
                              int slot, boolean selected) {
        if (!level.isClientSide() || !(entity instanceof Player player)) return;
        if (player.getMainHandItem() != stack || getMode(stack) != MODE_READER) return;

        HitResult hit = player.pick(READ_RANGE, 1.0f, false);
        if (hit.getType() != HitResult.Type.BLOCK) return;

        BlockHitResult blockHit = (BlockHitResult) hit;
        BlockPos pos = blockHit.getBlockPos();
        IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, blockHit.getDirection());
        if (storage == null) storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null);
        if (storage == null) return;

        int stored = storage.getEnergyStored();
        int capacity = storage.getMaxEnergyStored();
        int percent = capacity > 0 ? (int) ((long) stored * 100 / capacity) : 0;

        player.displayClientMessage(Component.translatable("message.electra.wrench_energy",
                level.getBlockState(pos).getBlock().getName(), stored, capacity, percent), true);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.electra.rose_gold_wrench").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.electra.wrench_mode", currentMode(stack).name())
                .withStyle(ChatFormatting.GOLD));
    }
}
