package com.electra.mod.block;

import com.electra.mod.blockentity.RedstoneConverterBlockEntity;
import com.electra.mod.setup.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RedstoneConverterBlock extends BaseEntityBlock {

    public static final MapCodec<RedstoneConverterBlock> CODEC = simpleCodec(RedstoneConverterBlock::new);

    /**
     * Allumé quand le convertisseur est actif : texture et lumière dans les deux sens.
     * Énergie → redstone : un réseau voisin contient de l'énergie (le bloc émet alors un signal).
     * Redstone → énergie : il reçoit un signal redstone (le bloc émet alors un faible courant).
     */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** Sens de la conversion : faux = énergie → redstone (par défaut), vrai = redstone → énergie. */
    public static final BooleanProperty FROM_REDSTONE = BooleanProperty.create("from_redstone");

    public RedstoneConverterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false).setValue(FROM_REDSTONE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, FROM_REDSTONE);
    }

    /** Accroupi + clic droit, main vide : change le sens de la conversion. */
    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level,
                                                        @NotNull BlockPos pos, @NotNull Player player,
                                                        @NotNull BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            boolean fromRedstone = !state.getValue(FROM_REDSTONE);
            // Repart éteint : le prochain tick relit le réseau ou le signal redstone
            level.setBlock(pos, state.setValue(FROM_REDSTONE, fromRedstone).setValue(POWERED, false), Block.UPDATE_ALL);
            // Les câbles voisins doivent revoir s'ils se raccordent (la capacité FE apparaît ou disparaît)
            level.invalidateCapabilities(pos);
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.4f, fromRedstone ? 0.6f : 0.5f);
            player.displayClientMessage(Component.translatable(fromRedstone
                    ? "message.electra.converter_from_redstone" : "message.electra.converter_to_redstone"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.electra.redstone_converter").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new RedstoneConverterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.REDSTONE_CONVERTER_BE.get(),
                (lvl, pos, st, be) -> be.tick());
    }

    // Dans le sens redstone → énergie, le bloc lit la redstone : il n'en émet pas

    @Override
    protected boolean isSignalSource(@NotNull BlockState state) {
        return !state.getValue(FROM_REDSTONE);
    }

    @Override
    protected int getSignal(@NotNull BlockState state, @NotNull BlockGetter level,
                            @NotNull BlockPos pos, @NotNull Direction direction) {
        return !state.getValue(FROM_REDSTONE) && state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected boolean hasAnalogOutputSignal(@NotNull BlockState state) {
        return !state.getValue(FROM_REDSTONE);
    }

    @Override
    protected int getAnalogOutputSignal(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        return !state.getValue(FROM_REDSTONE) && state.getValue(POWERED) ? 15 : 0;
    }
}