package com.tva.multiverse.entities;

import com.tva.multiverse.Constants;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.data.VariantStage;
import com.tva.multiverse.items.AgentTemPadItem;
import com.tva.multiverse.items.TemPadBaseItem;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Двойник игрока в альтернативной ветви: живёт, добывает ресурсы и реагирует на агентов УВИ. */
public final class VariantEntity extends PathfinderMob {

    private static final EntityDataAccessor<Optional<UUID>> ORIGINAL_UUID =
            SynchedEntityData.defineId(VariantEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<String> ORIGINAL_NAME =
            SynchedEntityData.defineId(VariantEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> STAGE =
            SynchedEntityData.defineId(VariantEntity.class, EntityDataSerializers.STRING);

    public VariantEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ORIGINAL_UUID, Optional.empty());
        builder.define(ORIGINAL_NAME, "Вариант");
        builder.define(STAGE, VariantStage.WOOD_AGE.name());
    }

    public void setVariantIdentity(UUID uuid, String name, VariantStage stage) {
        this.entityData.set(ORIGINAL_UUID, Optional.ofNullable(uuid));
        this.entityData.set(ORIGINAL_NAME, name == null ? "Вариант" : name);
        this.entityData.set(STAGE, stage.name());
        setCustomName(Component.literal("[Вариант] " + getOriginalName()));
        setCustomNameVisible(true);
        equipFor(stage);
    }

    public Optional<UUID> getOriginalUuid() {
        return this.entityData.get(ORIGINAL_UUID);
    }

    public String getOriginalName() {
        return this.entityData.get(ORIGINAL_NAME);
    }

    public VariantStage getStage() {
        return VariantStage.fromName(this.entityData.get(STAGE));
    }

    private boolean isEarlyStage() {
        return getStage().isEarly();
    }

    private void equipFor(VariantStage stage) {
        setItemSlot(EquipmentSlot.MAINHAND, stage.mainHandStack());
        setItemSlot(EquipmentSlot.CHEST, stage.chestStack());
        setItemSlot(EquipmentSlot.OFFHAND, stage.offHandStack());
    }

    private static boolean isAgent(Player player) {
        if (player instanceof ServerPlayer serverPlayer
                && TvaRoleSystem.role(serverPlayer) != TvaRoleSystem.TvaRole.NONE) {
            return true;
        }
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
        return held.getItem() instanceof TemPadBaseItem || off.getItem() instanceof TemPadBaseItem;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new VariantSurvivalGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, ServerPlayer.class, 16.0F,
                1.2D, 1.6D, p -> isEarlyStage() && p instanceof Player player && isAgent(player)));
        this.goalSelector.addGoal(3, new VariantMeleeGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, ServerPlayer.class,
                16, true, false, p -> !isEarlyStage() && p instanceof Player player && isAgent(player)));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.getHealth() >= 8.0F || isEarlyStage()) {
            return;
        }
        ItemStack offhand = this.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.isEmpty()) {
            return;
        }
        if (offhand.is(Items.GOLDEN_APPLE)) {
            offhand.shrink(1);
            this.heal(4.0F);
            setItemSlot(EquipmentSlot.OFFHAND, offhand);
        } else if (offhand.is(Items.ENDER_PEARL)) {
            offhand.shrink(1);
            setItemSlot(EquipmentSlot.OFFHAND, offhand);
            Vec3 p = this.position();
            for (int i = 0; i < 16; i++) {
                BlockPos candidate = new BlockPos(
                        (int) (p.x + (this.random.nextDouble() - 0.5) * 16.0),
                        (int) p.y,
                        (int) (p.z + (this.random.nextDouble() - 0.5) * 16.0));
                if (this.level().getBlockState(candidate).isAir()
                        && !this.level().getBlockState(candidate.below()).isAir()) {
                    this.teleportTo(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                    break;
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof ServerPlayer player
                && player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof AgentTemPadItem
                && this.random.nextFloat() < 0.15F) {
            ItemStack stolen = player.getItemInHand(InteractionHand.MAIN_HAND).copy();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            setItemSlot(EquipmentSlot.OFFHAND, stolen);
            openRandomDoor();
            player.sendSystemMessage(Component.literal("§c[УВИ] Вариант выбил ваш Темпад!"));
        }
        return hit;
    }

    private void openRandomDoor() {
        if (!(this.level() instanceof ServerLevel level) || level.getServer() == null) {
            return;
        }
        MultiverseSavedData data = MultiverseSavedData.getOrCreate(level.getServer().overworld());
        List<TimelineBranch> branches = List.copyOf(data.getBranches());
        if (branches.isEmpty()) {
            return;
        }
        TimelineBranch branch = branches.get(this.random.nextInt(branches.size()));
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.parse(branch.dimensionName()));
        TimeDoorEntity door = new TimeDoorEntity(
                com.tva.multiverse.registry.ModEntityTypes.TIME_DOOR.get(), level);
        door.setPos(this.getX(), this.getY(), this.getZ());
        door.setYRot(this.getYRot());
        door.setDestination(key, branch.nexusOrigin());
        level.addFreshEntity(door);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OriginalUuid")) {
            this.entityData.set(ORIGINAL_UUID, Optional.of(tag.getUUID("OriginalUuid")));
        }
        this.entityData.set(ORIGINAL_NAME, tag.getString("OriginalName"));
        this.entityData.set(STAGE, VariantStage.fromName(tag.getString("Stage")).name());
        setCustomName(Component.literal("[Вариант] " + getOriginalName()));
        setCustomNameVisible(true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getOriginalUuid().ifPresent(uuid -> tag.putUUID("OriginalUuid", uuid));
        tag.putString("OriginalName", getOriginalName());
        tag.putString("Stage", getStage().name());
    }

    /** Имитация выживания: ищет бревно/руду, подходит, машет рукой и ломает блок. */
    private static final class VariantSurvivalGoal extends Goal {

        private final VariantEntity mob;
        private int cooldown;

        private VariantSurvivalGoal(VariantEntity mob) {
            this.mob = mob;
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public void start() {
            cooldown = 40 + mob.random.nextInt(40);
        }

        @Override
        public void tick() {
            if (--cooldown > 0) {
                return;
            }
            cooldown = 120;
            BlockPos base = mob.blockPosition();
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    for (int dy = -2; dy <= 3; dy++) {
                        BlockPos pos = base.offset(dx, dy, dz);
                        BlockState state = mob.level().getBlockState(pos);
                        if (!(state.is(BlockTags.LOGS) || state.is(BlockTags.IRON_ORES)
                                || state.is(BlockTags.DIAMOND_ORES))) {
                            continue;
                        }
                        mob.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.0D);
                        if (pos.distSqr(mob.blockPosition()) <= 6.25D) {
                            mob.swing(InteractionHand.MAIN_HAND);
                            mob.level().destroyBlock(pos, true, mob, 0);
                            cooldown = 160;
                            return;
                        }
                    }
                }
            }
        }
    }

    /** Бой на поздних стадиях (на ранних Вариант убегает через AvoidEntityGoal). */
    private static final class VariantMeleeGoal extends MeleeAttackGoal {

        private final VariantEntity mob;

        private VariantMeleeGoal(VariantEntity mob) {
            super(mob, 1.0D, false);
            this.mob = mob;
        }

        @Override
        public boolean canUse() {
            return !mob.isEarlyStage() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !mob.isEarlyStage() && super.canContinueToUse();
        }
    }
}
