package io.github.alexf6.puebloyparamo.block;

import io.github.alexf6.puebloyparamo.logic.ConnectedPanel;
import io.github.alexf6.puebloyparamo.logic.ConnectedPanel.Cell;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Cortina metálica de local o garaje. Todas las unidas en el mismo plano se enrollan juntas, a mano o con redstone.
 * Abierta, solo queda el rollo en la casilla más alta de cada columna; las demás no se ven ni estorban.
 */
public class RollingShutterBlock extends HorizontalDirectionalBlock {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** Si encima no hay otra cortina: es la que lleva el rollo. */
    public static final BooleanProperty TOP = BooleanProperty.create("top");

    /** Tope de casillas que se mueven a la vez: una puerta de 8 x 8. */
    private static final int MAX_PANEL = 64;
    private static final Map<Direction, VoxelShape> CLOSED = FacingShapes.of(0, 0, 7, 16, 16, 9);
    private static final Map<Direction, VoxelShape> ROLL = FacingShapes.of(0, 11, 5, 16, 16, 11);

    public RollingShutterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(OPEN, false).setValue(POWERED, false).setValue(TOP, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, TOP);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        boolean powered = context.getLevel().hasNeighborSignal(context.getClickedPos());
        return state.setValue(TOP, !isSamePanel(state, context.getLevel().getBlockState(context.getClickedPos().above())))
                .setValue(POWERED, powered).setValue(OPEN, powered);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(OPEN)) {
            return CLOSED.get(state.getValue(FACING));
        }
        return state.getValue(TOP) ? ROLL.get(state.getValue(FACING)) : Shapes.empty();
    }

    /** Si se quita la de arriba, la siguiente pasa a llevar el rollo: abierta, nunca queda una columna invisible. */
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random) {
        return direction == Direction.UP ? state.setValue(TOP, !isSamePanel(state, neighbor)) : state;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            setPanel(level, pos, state, !state.getValue(OPEN));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block source, Orientation orientation,
            boolean movedByPiston) {
        boolean powered = level.hasNeighborSignal(pos);
        if (level.isClientSide() || powered == state.getValue(POWERED)) {
            return;
        }
        BlockState updated = state.setValue(POWERED, powered);
        level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
        if (powered != state.getValue(OPEN)) {
            setPanel(level, pos, updated, powered);
        }
    }

    private static void setPanel(Level level, BlockPos pos, BlockState state, boolean open) {
        Direction side = state.getValue(FACING).getClockWise();
        for (Cell cell : ConnectedPanel.find(new Cell(0, 0),
                cell -> isSamePanel(state, level.getBlockState(at(pos, side, cell))), MAX_PANEL)) {
            BlockPos target = at(pos, side, cell);
            level.setBlock(target, level.getBlockState(target).setValue(OPEN, open), Block.UPDATE_CLIENTS);
        }
        level.playSound(null, pos, open ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS, 1.0F, 0.7F + level.getRandom().nextFloat() * 0.1F);
    }

    private static BlockPos at(BlockPos origin, Direction side, Cell cell) {
        return origin.relative(side, cell.along()).above(cell.y());
    }

    /** Mismo plano y mismo eje; el color no importa. */
    private static boolean isSamePanel(BlockState state, BlockState other) {
        return other.getBlock() instanceof RollingShutterBlock
                && other.getValue(FACING).getAxis() == state.getValue(FACING).getAxis();
    }

    /** Abierta se puede pasar caminando; cerrada, los aldeanos y animales la rodean. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return state.getValue(OPEN) && !state.getValue(TOP);
    }
}
