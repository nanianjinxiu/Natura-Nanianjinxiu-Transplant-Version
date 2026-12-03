package top.nanianjinxiu.naturananianjinxiu.block.cloud;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class CloudBlock extends Block {
    private static final VoxelShape BASE = box(0, 0, 0, 16, 1, 16);
    private final boolean sulfur;

    public CloudBlock(Properties properties, boolean sulfur) {
        super(properties);
        this.sulfur = sulfur;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockState(pos.below()).getBlock() instanceof CloudBlock ? Shapes.empty() : BASE;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        entity.fallDistance = 0.0F;
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction side) {
        return adjacent.getBlock() instanceof CloudBlock || super.skipRendering(state, adjacent, side);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (sulfur && entity instanceof AbstractArrow arrow && arrow.isOnFire() && !level.isClientSide) {
            ignite(level, pos, arrow.getOwner());
            return;
        }
        Vec3 motion = entity.getDeltaMovement();
        if (motion.y < 0.0) {
            entity.setDeltaMovement(motion.x, motion.y * 0.005, motion.z);
        }
        entity.fallDistance = 0.0F;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!sulfur || !player.getItemInHand(hand).is(Items.FLINT_AND_STEEL)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ignite(level, pos, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean dropFromExplosion(Explosion explosion) {
        return false;
    }

    private void ignite(Level level, BlockPos pos, Entity source) {
        if (level.removeBlock(pos, false)) {
            level.explode(source, pos.getX(), pos.getY(), pos.getZ(), 1.0F, false, Level.ExplosionInteraction.BLOCK);
        }
    }
}
