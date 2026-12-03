package top.nanianjinxiu.naturananianjinxiu.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import top.nanianjinxiu.naturananianjinxiu.NaturaNanianjinxiu;
import top.nanianjinxiu.naturananianjinxiu.config.EntityConfig;
import top.nanianjinxiu.naturananianjinxiu.item.MaterialItems;

public abstract class AbstractHeatscarSpider extends Spider {
    private static final ResourceLocation LOOT_TABLE =
            ResourceLocation.fromNamespaceAndPath(NaturaNanianjinxiu.MODID, "entities/heatscarspider");

    protected AbstractHeatscarSpider(EntityType<? extends AbstractHeatscarSpider> type, Level level) {
        super(type, level);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return LOOT_TABLE;
    }

    @Nullable
    @Override
    public ItemEntity spawnAtLocation(ItemLike item, int offsetY) {
        return spawnAtLocation(new ItemStack(MaterialItems.FLAME_STRING.get()), (float) offsetY);
    }

    @Override
    protected void jumpFromGround() {
        double jump = 0.62D;
        if (hasEffect(MobEffects.JUMP)) {
            jump += (getEffect(MobEffects.JUMP).getAmplifier() + 1) * 0.1F;
        }
        Vec3 movement = getDeltaMovement();
        setDeltaMovement(movement.x, jump, movement.z);
        if (isSprinting()) {
            float yaw = getYRot() * 0.017453292F;
            setDeltaMovement(getDeltaMovement().add(-Mth.sin(yaw) * 0.2F, 0.0D, Mth.cos(yaw) * 0.2F));
        }
        hasImpulse = true;
        ForgeHooks.onLivingJump(this);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        // 旧版先执行父类摔落，再额外按 ceil(distance - 5) 结算，并非简单的五格免摔。
        if (ForgeHooks.onLivingFall(this, distance, multiplier) == null) {
            return false;
        }
        boolean damaged = super.causeFallDamage(distance, multiplier, source);
        int extraDamage = Mth.ceil(distance - 5.0F);
        if (extraDamage > 0) {
            playSound(extraDamage > 4 ? SoundEvents.GENERIC_BIG_FALL : SoundEvents.GENERIC_SMALL_FALL, 1.0F, 1.0F);
            damaged |= hurt(damageSources().fall(), extraDamage);
            BlockPos pos = BlockPos.containing(getX(), getY() - 0.20000000298023224D, getZ());
            BlockState state = level().getBlockState(pos);
            SoundType sound = state.getSoundType(level(), pos, this);
            playSound(sound.getStepSound(), sound.getVolume() * 0.5F, sound.getPitch() * 0.75F);
        }
        return damaged;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!super.doHurtTarget(target)) {
            return false;
        }
        // 旧版判断 EntityLiving，对应现在的 Mob，不能改成包含玩家的 LivingEntity。
        if (target instanceof Mob) {
            int seconds = switch (level().getDifficulty()) {
                case NORMAL -> 5;
                case HARD -> 10;
                default -> 0;
            };
            if (seconds > 0) {
                target.setSecondsOnFire(seconds);
            }
        }
        return true;
    }

    public static boolean checkHeatscarSpawnRules(EntityType<? extends AbstractHeatscarSpider> type,
                                                  ServerLevelAccessor level, MobSpawnType reason,
                                                  BlockPos pos, RandomSource random) {
        return EntityConfig.ENABLE_HEATSCAR_SPIDER.get() && level.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
        // 旧版覆盖了蜘蛛的亮度检查，不能调用原版 Monster 的生成条件。
        return EntityConfig.ENABLE_HEATSCAR_SPIDER.get() && level.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return super.checkSpawnObstruction(level) && level.noCollision(this);
    }
}
