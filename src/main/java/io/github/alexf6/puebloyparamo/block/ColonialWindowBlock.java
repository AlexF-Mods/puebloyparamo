package io.github.alexf6.puebloyparamo.block;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Ventana colonial: una reja de madera hacia la calle y dos contraventanas que se abren hacia adentro. Al usarla se
 * abren o cierran también las de la misma columna, hasta {@link #MAX_COLUMN} en cada dirección. La reja nunca deja pasar.
 */
public class ColonialWindowBlock extends HorizontalDirectionalBlock {

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

    private static final int MAX_COLUMN = 4;
    /** Reja, marco y hojas cerradas, en dieciseisavos, mirando al norte. Las hojas abiertas no estorban el paso. */
    private static final Map<Direction, VoxelShape> SHAPES = FacingShapes.of(0, 0, 0, 16, 16, 5);

    public ColonialWindowBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    /** La reja mira a quien la coloca. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        boolean open = !state.getValue(OPEN);
        level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_ALL);
        setColumn(level, pos, state.getValue(FACING), Direction.UP, open);
        setColumn(level, pos, state.getValue(FACING), Direction.DOWN, open);
        level.playSound(null, pos, open ? SoundEvents.WOODEN_TRAPDOOR_OPEN : SoundEvents.WOODEN_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.1F);
        return InteractionResult.SUCCESS;
    }

    private void setColumn(Level level, BlockPos from, Direction facing, Direction way, boolean open) {
        BlockPos next = from.relative(way);
        for (int i = 0; i < MAX_COLUMN; i++, next = next.relative(way)) {
            BlockState neighbor = level.getBlockState(next);
            if (!(neighbor.getBlock() instanceof ColonialWindowBlock) || neighbor.getValue(FACING) != facing) {
                return;
            }
            level.setBlock(next, neighbor.setValue(OPEN, open), Block.UPDATE_ALL);
        }
    }

    /** Los aldeanos y animales lo rodean: sin esto, un bloque que no es un cubo completo cuenta como paso libre. */
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
