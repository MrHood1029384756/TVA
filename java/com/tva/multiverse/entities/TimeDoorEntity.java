package com.tva.multiverse.entities;

import com.tva.multiverse.Constants;
import com.tva.multiverse.registry.ModEntityTypes;
import com.tva.multiverse.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

/** Временная Дверь: портал 1.3 x 2.4 блока с телепортацией через DimensionTransition. */
public final class TimeDoorEntity extends Entity {

    private static final EntityDataAccessor<Integer> LIFE_TICKS =
            SynchedEntityData.defineId(TimeDoorEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_LIFE =
            SynchedEntityData.defineId(TimeDoorEntity.class, EntityDataSerializers.INT);

    private ResourceKey<Level> targetDimension = Level.OVERWORLD;
    private BlockPos targetPos = new BlockPos(0, 64, 0);

    /** Оранжевая пыль УВИ #FF6A00. */
    private static final DustParticleOptions TVA_ORANGE_PARTICLE =
            new DustParticleOptions(new Vector3f(1.0F, 0.415F, 0.0F), 1.2F);

    public TimeDoorEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true; // дверь не проваливается и не смещается
    }

    public void setDestination(ResourceKey<Level> dimension, BlockPos pos) {
        this.targetDimension = dimension;
        this.targetPos = pos.immutable();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LIFE_TICKS, 0);
        builder.define(MAX_LIFE, Constants.TIME_DOOR_LIFETIME_TICKS); // 300 тиков = 15 секунд
    }

    public int getLifeTicks() {
        return this.entityData.get(LIFE_TICKS);
    }

    public int getMaxLife() {
        return this.entityData.get(MAX_LIFE);
    }

    @Override
    public void tick() {
        super.tick();
        int ticks = getLifeTicks() + 1;
        this.entityData.set(LIFE_TICKS, ticks);

        if (ticks == 1 && !this.level().isClientSide()) {
            this.level().playSound(null, this.blockPosition(), ModSoundEvents.TIME_DOOR_OPEN.get(),
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        if (this.level().isClientSide()) {
            double rx = (this.random.nextDouble() - 0.5) * 1.3;
            double ry = this.random.nextDouble() * 2.4;
            double rz = (this.random.nextDouble() - 0.5) * 0.3;
            this.level().addParticle(TVA_ORANGE_PARTICLE,
                    this.getX() + rx, this.getY() + ry, this.getZ() + rz, 0.0, 0.02, 0.0);
            return;
        }

        // Гарантированный хитбокс 1.6 x 2.5 x 1.6 — не зависит от registration-хитбокса сущности.
        if (ticks > 5 && ticks < getMaxLife() - 5) {
            AABB portalBox = new AABB(
                    this.getX() - 0.8, this.getY(), this.getZ() - 0.8,
                    this.getX() + 0.8, this.getY() + 2.5, this.getZ() + 0.8);
            List<Entity> entities = this.level().getEntities(this, portalBox,
                    e -> !(e instanceof TimeDoorEntity) && !e.isOnPortalCooldown());
            for (Entity entity : entities) {
                teleportEntityThroughDoor(entity);
            }
        }

        if (ticks >= getMaxLife()) {
            this.discard();
        }
    }

    private void teleportEntityThroughDoor(Entity entity) {
        if (!(this.level() instanceof ServerLevel currentServerLevel)) {
            return;
        }
        ServerLevel destLevel = currentServerLevel.getServer().getLevel(this.targetDimension);
        if (destLevel == null) {
            if (entity instanceof ServerPlayer player) {
                player.sendSystemMessage(Component.literal(
                        "§c[УВИ ОШИБКА] Измерение назначения не найдено: " + this.targetDimension.location()));
            }
            entity.setPortalCooldown(20);
            return;
        }

        entity.setPortalCooldown(60);
        Vec3 targetVec = new Vec3(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5);

        if (destLevel == currentServerLevel) {
            entity.teleportTo(targetVec.x, targetVec.y, targetVec.z);
            return;
        }

        DimensionTransition transition = new DimensionTransition(
                destLevel, targetVec, Vec3.ZERO,
                entity.getYRot(), entity.getXRot(), DimensionTransition.DO_NOTHING);
        entity.changeDimension(transition);
    }

    /** Спавн двери в 2.5 блоках перед взглядом игрока. */
    public static void spawnTimeDoorInFrontOfPlayer(ServerPlayer player,
                                                    ResourceKey<Level> targetDim, BlockPos targetPos) {
        ServerLevel level = player.serverLevel();
        Vec3 lookVec = player.getLookAngle();
        Vec3 spawnPos = player.position().add(lookVec.x * 2.5, 0.0, lookVec.z * 2.5);

        TimeDoorEntity door = new TimeDoorEntity(ModEntityTypes.TIME_DOOR.get(), level);
        door.setPos(spawnPos.x, player.getY(), spawnPos.z);
        door.setYRot(player.getYRot());
        door.setDestination(targetDim, targetPos);
        level.addFreshEntity(door);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("TargetDim")) {
            ResourceLocation dimLoc = ResourceLocation.parse(tag.getString("TargetDim"));
            this.targetDimension = ResourceKey.create(Registries.DIMENSION, dimLoc);
        }
        if (tag.contains("TargetX")) {
            this.targetPos = new BlockPos(tag.getInt("TargetX"), tag.getInt("TargetY"), tag.getInt("TargetZ"));
        }
        this.entityData.set(LIFE_TICKS, tag.getInt("LifeTicks"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("TargetDim", this.targetDimension.location().toString());
        tag.putInt("TargetX", this.targetPos.getX());
        tag.putInt("TargetY", this.targetPos.getY());
        tag.putInt("TargetZ", this.targetPos.getZ());
        tag.putInt("LifeTicks", getLifeTicks());
    }
}
