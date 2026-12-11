package com.electra.mod.block;

import com.electra.mod.blockentity.LogicGateBlockEntity;
import com.electra.mod.setup.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Porte logique ou interrupteur au FE : un boîtier un peu plus large qu'un câble, posé en ligne
 * avec les câbles. La sortie pointe dans la direction où regarde le joueur au moment de la pose.
 * Répartition des faces : voir GateType.
 *
 * Les voyants (INPUT_A, INPUT_B, OUTPUT) ne servent qu'à l'affichage ; la logique est dans l'entité.
 */
public class LogicGateBlock extends BaseEntityBlock {

    public static final MapCodec<LogicGateBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    GateType.CODEC.fieldOf("gate").forGetter(LogicGateBlock::getType),
                    propertiesCodec()
            ).apply(instance, LogicGateBlock::new));

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** Entrée A (gauche de la sortie) alimentée. */
    public static final BooleanProperty INPUT_A = BooleanProperty.create("input_a");
    /** Entrée B (droite de la sortie) alimentée. */
    public static final BooleanProperty INPUT_B = BooleanProperty.create("input_b");
    /** Sortie active. */
    public static final BooleanProperty OUTPUT = BooleanProperty.create("output");
    /** Interrupteur enclenché (inutilisé par les portes). */
    public static final BooleanProperty ON = BooleanProperty.create("on");
    /** Horloge et temporisateur : réglage de la durée, de 1 à 4 (voir clockPhaseTicks). Inutilisé ailleurs. */
    public static final IntegerProperty DELAY = BlockStateProperties.DELAY;

    private final GateType type;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public LogicGateBlock(GateType type, Properties properties) {
        super(properties);
        this.type = type;
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(INPUT_A, false).setValue(INPUT_B, false)
                .setValue(OUTPUT, false).setValue(ON, false).setValue(DELAY, 1));
        for (Direction facing : Direction.Plane.HORIZONTAL) shapes.put(facing, buildShape(facing));
    }

    public GateType getType() { return type; }

    /** Horloge : durée d'une phase (allumée ou éteinte) en ticks : 0,5 s, 1 s, 2 s, 4 s. */
    public static int clockPhaseTicks(int delay) {
        return switch (delay) {
            case 2 -> 20;
            case 3 -> 40;
            case 4 -> 80;
            default -> 10;
        };
    }

    // ── Faces ──────────────────────────────────────────────────────────────

    public static Direction inputA(Direction facing) { return facing.getCounterClockWise(); }
    public static Direction inputB(Direction facing) { return facing.getClockWise(); }
    public static Direction powerSide(Direction facing) { return facing.getOpposite(); }

    /** Faces raccordables (câbles et capacité FE) pour une orientation donnée. */
    public boolean isPort(Direction facing, Direction side) {
        if (side == facing) return true;
        if (type.hasInputs() && side == inputA(facing)) return true;
        if (type.hasInputB() && side == inputB(facing)) return true;
        return type.hasPowerSide() && side == powerSide(facing);
    }

    // ── Forme : boîtier 10×8×10 + embouts de raccordement ─────────────────

    private VoxelShape buildShape(Direction facing) {
        VoxelShape shape = Block.box(3, 4, 3, 13, 12, 13);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!isPort(facing, side)) continue;
            shape = Shapes.or(shape, switch (side) {
                case NORTH -> Block.box(5, 5, 0, 11, 11, 3);
                case SOUTH -> Block.box(5, 5, 13, 11, 11, 16);
                case WEST -> Block.box(0, 5, 5, 3, 11, 11);
                default -> Block.box(13, 5, 5, 16, 11, 11);
            });
        }
        return shape;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level,
                                           @NotNull BlockPos pos, @NotNull CollisionContext context) {
        return shapes.get(state.getValue(FACING));
    }

    // ── États ──────────────────────────────────────────────────────────────

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, INPUT_A, INPUT_B, OUTPUT, ON, DELAY);
    }

    /** La sortie pointe vers l'avant du joueur, comme un répéteur posé « dans le sens du courant ». */
    @Override
    public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected @NotNull BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    // ── Interaction : l'interrupteur se manœuvre au clic droit ;
    //    l'horloge, le temporisateur et le compteur se règlent au clic droit, main vide ─────

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level,
                                                        @NotNull BlockPos pos, @NotNull Player player,
                                                        @NotNull BlockHitResult hit) {
        if (cycleSetting(state, level, pos, player)) return InteractionResult.sidedSuccess(level.isClientSide());
        if (type != GateType.SWITCH) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            boolean on = !state.getValue(ON);
            level.setBlock(pos, state.setValue(ON, on), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3f, on ? 0.6f : 0.5f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Vrai pour les composants qui ont un réglage : horloge et temporisateur (délai), compteur (seuil). */
    public boolean hasSetting() {
        return type == GateType.CLOCK || type == GateType.TIMER || type == GateType.COUNTER;
    }

    /**
     * Passe au réglage suivant (clic droit à main nue, ou clé en mode configuration).
     * Renvoie faux, sans rien faire, si ce composant n'a pas de réglage. Les effets n'ont lieu que côté serveur.
     */
    public boolean cycleSetting(BlockState state, Level level, BlockPos pos, Player player) {
        if (!hasSetting()) return false;
        if (level.isClientSide()) return true;
        if (type == GateType.COUNTER) {
            if (level.getBlockEntity(pos) instanceof LogicGateBlockEntity gate) {
                int target = gate.cycleCounterTarget();
                level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.4f, 0.6f);
                player.displayClientMessage(Component.translatable("message.electra.counter_target", target), true);
            }
            return true;
        }
        int delay = state.getValue(DELAY) % 4 + 1;
        level.setBlock(pos, state.setValue(DELAY, delay), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.4f, 0.5f + 0.1f * delay);
        int ticks = clockPhaseTicks(delay);
        String seconds = ticks % 20 == 0 ? String.valueOf(ticks / 20) : String.valueOf(ticks / 20.0);
        player.displayClientMessage(Component.translatable(
                type == GateType.CLOCK ? "message.electra.clock_phase" : "message.electra.timer_delay", seconds), true);
        return true;
    }

    /**
     * Clic de la clé en mode configuration : règle le composant s'il a un réglage, sinon le tourne d'un quart
     * de tour. Accroupi, la clé tourne toujours le composant. L'interrupteur, lui, garde son clic habituel
     * (réponse PASS) : on le tourne en s'accroupissant.
     */
    public InteractionResult configureWithWrench(BlockState state, Level level, BlockPos pos, Player player) {
        if (!player.isShiftKeyDown()) {
            if (type == GateType.SWITCH) return InteractionResult.PASS;
            if (cycleSetting(state, level, pos, player)) return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(FACING, state.getValue(FACING).getClockWise()), Block.UPDATE_ALL);
            // Les faces raccordables ont changé : les câbles voisins doivent relire la capacité FE
            level.invalidateCapabilities(pos);
            level.playSound(null, pos, SoundEvents.COMPARATOR_CLICK, SoundSource.BLOCKS, 0.4f, 0.8f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.electra." + type.id()).withStyle(ChatFormatting.GRAY));
    }

    // ── Entité de bloc ─────────────────────────────────────────────────────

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
        return new LogicGateBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state,
                                                                  @NotNull BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return createTickerHelper(type, ModBlockEntities.LOGIC_GATE_BE.get(), (lvl, pos, st, be) -> be.tick());
    }
}
