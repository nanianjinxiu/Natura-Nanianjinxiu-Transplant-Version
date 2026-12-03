package top.nanianjinxiu.naturananianjinxiu.block.mushroom;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LargeGlowshroomBlock extends Block {
    private final GlowshroomBlocks.Color color;
    private final Supplier<GlowshroomBlock> small;

    public LargeGlowshroomBlock(Properties properties, GlowshroomBlocks.Color color, Supplier<GlowshroomBlock> small) {
        super(properties);
        this.color = color;
        this.small = small;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction side) {
        if (adjacent.getBlock() instanceof LargeGlowshroomBlock shroom
                && shroom.color != GlowshroomBlocks.Color.GREEN) {
            return true;
        }
        return super.skipRendering(state, adjacent, side);
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < 0) {
            entity.setDeltaMovement(movement.x, movement.y * 0.25, movement.z);
        } else if (movement.y == 0) {
            entity.setDeltaMovement(movement.x * 0.25, movement.y, movement.z * 0.25);
        }
        entity.fallDistance -= 0.25F;
        if (!level.isClientSide && entity instanceof Mob mob) {
            mob.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(small.get());
    }
}
