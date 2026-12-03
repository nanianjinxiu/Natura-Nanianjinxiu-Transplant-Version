package top.nanianjinxiu.naturananianjinxiu.block.terrain;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HeatSandBlock extends FallingBlock {
    static final VoxelShape COLLISION = box(0, 0, 0, 16, 14, 16);

    public HeatSandBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        hurtEntity(level, entity);
    }

    static void hurtEntity(Level level, Entity entity) {
        if (level.isClientSide) {
            return;
        }
        if (entity instanceof Player player) {
            if (player.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
                player.hurt(level.damageSources().inFire(), 1.0F);
            }
        } else if (entity instanceof Mob mob && !mob.fireImmune()) {
            mob.hurt(level.damageSources().inFire(), 1.0F);
        }
    }
}
