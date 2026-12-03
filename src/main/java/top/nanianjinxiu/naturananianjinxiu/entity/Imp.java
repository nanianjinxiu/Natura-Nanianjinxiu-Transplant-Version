package top.nanianjinxiu.naturananianjinxiu.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import top.nanianjinxiu.naturananianjinxiu.item.BerryItems;
import top.nanianjinxiu.naturananianjinxiu.item.NetherFoodItems;

public class Imp extends Animal {
    public Imp(EntityType<? extends Imp> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        // 旧版只覆盖生命，保留 Animal 的默认移动速度 0.7。
        return Animal.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PanicGoal(this, (double) 0.38F));
        // 使用当前保留的旧版 soups 食物；旧版没有把原版蘑菇煲加入引诱物。
        goalSelector.addGoal(2, new TemptGoal(this, (double) 0.3F,
                Ingredient.of(NetherFoodItems.GLOWSHROOM_STEW.get(),
                        BerryItems.BERRY_MEDLEY.get()), false));
        goalSelector.addGoal(3, new BreedGoal(this, 0.25D));
        goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Player.class, 8.0F, 0.25D, (double) 0.3F));
        goalSelector.addGoal(5, new FollowParentGoal(this, (double) 0.28F));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.25D));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        // 旧版 soups 元数据 >= 4：荧光蘑菇汤（4～8）和浆果杂烩（9）。
        return stack.is(NetherFoodItems.GLOWSHROOM_STEW.get()) || stack.is(BerryItems.BERRY_MEDLEY.get());
    }

    @Override
    protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        // 旧版即使在创造模式也会先返还碗，再判断是否消耗食物。
        ItemStack bowl = new ItemStack(Items.BOWL);
        if (!player.getInventory().add(bowl)) {
            player.drop(bowl, false);
        }
        super.usePlayerItem(player, hand, stack);
    }

    @Nullable
    @Override
    public Imp getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ModEntities.IMP.get().create(level);
    }

    public static boolean checkImpSpawnRules(EntityType<Imp> type, ServerLevelAccessor level,
                                             MobSpawnType reason, BlockPos pos, RandomSource random) {
        return isNetherEnvironment(level);
    }

    private static boolean isNetherEnvironment(LevelAccessor level) {
        return level.dimensionType().ultraWarm()
                || level.dimensionType().effectsLocation().equals(BuiltinDimensionTypes.NETHER_EFFECTS);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
        return isNetherEnvironment(level);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return super.checkSpawnObstruction(level) && level.noCollision(this);
    }

    @Nullable
    @Override
    public ItemEntity spawnAtLocation(ItemLike item, int offsetY) {
        return spawnAtLocation(new ItemStack(NetherFoodItems.IMP_MEAT_RAW.get()), (float) offsetY);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PIG_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.PIG_STEP, 0.15F, 1.0F);
    }
}
