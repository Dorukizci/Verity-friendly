/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.world.DifficultyInstance
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.SpawnGroupData
 *  net.minecraft.world.entity.ai.attributes.AttributeSupplier$Builder
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.Goal$Flag
 *  net.minecraft.world.entity.ai.goal.LookAtPlayerGoal
 *  net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.GameRules$BooleanValue
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.network.PacketDistributor
 */
package varmite.verity.entity.custom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import varmite.verity.FriendlyValidator;
import varmite.verity.VerityConfig;
import varmite.verity.entity.custom.BoxEntity;
import varmite.verity.entity.custom.VerityDemonEntity;
import varmite.verity.event.ModEvents;
import varmite.verity.event.WorldSpawnData;
import varmite.verity.network.ModNetwork;
import varmite.verity.network.PlayTtsPayload;
import varmite.verity.sounds.ModSounds;

public class VerityEntity
extends PathfinderMob {
    private static final EntityDataAccessor<String> TEXTURE_PATH = SynchedEntityData.m_135353_(VerityEntity.class, (EntityDataSerializer)EntityDataSerializers.f_135030_);
    public static final EntityDataAccessor<Boolean> IS_TALKING = SynchedEntityData.m_135353_(VerityEntity.class, (EntityDataSerializer)EntityDataSerializers.f_135035_);
    private static final EntityDataAccessor<Integer> TALK_FRAME = SynchedEntityData.m_135353_(VerityEntity.class, (EntityDataSerializer)EntityDataSerializers.f_135028_);
    public static final EntityDataAccessor<Integer> BOUNCE_START_TICK = SynchedEntityData.m_135353_(VerityEntity.class, (EntityDataSerializer)EntityDataSerializers.f_135028_);
    public static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.m_135353_(VerityEntity.class, (EntityDataSerializer)EntityDataSerializers.f_135041_);
    private int consecutiveBadMessages = 0;
    private boolean hasTransformed = false;
    private int talkTicks = 0;
    private int talkEndTick = -1;
    public int animationTicks = 140;
    public int clientAnimationTicks = -1;
    public int clientIntroTicks = 0;
    public int clientIntroDelay = 0;
    public volatile boolean clientIsTalking = false;
    public float clientRollAngle = 0.0f;
    public float clientRollAngleO = 0.0f;
    private boolean hasTriggeredDay2 = false;
    private static final List<String> VALID_VARIANTS = List.of("crazy_talking", "happy", "happy_sleep", "happy_talking", "hurt", "neutral", "noface", "serious_1", "serious_2", "serious_3", "serious_talking", "evil", "evil_talking", "smiling_evil", "crazy", "neutral_talking");
    public static final String VARIANT_DEFAULT = "happy";

    public VerityEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.f_19811_ = true;
        this.m_21530_();
    }

    public boolean m_6094_() {
        return true;
    }

    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(TEXTURE_PATH, (Object)"verity:textures/entity/happy.png");
        this.f_19804_.m_135372_(IS_TALKING, (Object)false);
        this.f_19804_.m_135372_(TALK_FRAME, (Object)0);
        this.f_19804_.m_135372_(BOUNCE_START_TICK, (Object)-1000);
        this.f_19804_.m_135372_(OWNER_UUID, Optional.empty());
    }

    public Optional<UUID> getOwnerUUID() {
        return (Optional)this.f_19804_.m_135370_(OWNER_UUID);
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.f_19804_.m_135381_(OWNER_UUID, Optional.ofNullable(uuid));
    }

    public SpawnGroupData m_6518_(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag pDataTag) {
        Player closestPlayer = pLevel.m_45930_((Entity)this, 10.0);
        if (closestPlayer != null) {
            this.setOwnerUUID(closestPlayer.m_20148_());
        }
        return super.m_6518_(pLevel, pDifficulty, pReason, pSpawnData, pDataTag);
    }

    public void triggerBoxDrop() {
        if (!this.m_9236_().f_46443_) {
            this.m_20194_().execute(() -> {
                WorldSpawnData data = WorldSpawnData.get((ServerLevel)this.m_9236_());
                data.verityKarma = 10.0f;
                data.m_77762_();
            });
            this.setVariant("hurt");
            this.animationTicks = 0;
            this.f_19804_.m_135381_(BOUNCE_START_TICK, (Object)1);
        }
    }

    public void m_7350_(EntityDataAccessor<?> key) {
        super.m_7350_(key);
        if (this.m_9236_().f_46443_ && BOUNCE_START_TICK.equals(key) && (Integer)this.f_19804_.m_135370_(BOUNCE_START_TICK) > 0) {
            this.clientAnimationTicks = 50;
        }
    }

    public boolean m_142535_(float fallDistance, float multiplier, DamageSource source) {
        if (!this.m_9236_().f_46443_) {
            if (fallDistance > 0.75f) {
                ModEvents.schedule(() -> {
                    if (!this.m_213877_()) {
                        double bounceStrength = Math.min(Math.sqrt(fallDistance) * 0.22, 0.7);
                        this.m_20334_(this.m_20184_().f_82479_, bounceStrength, this.m_20184_().f_82481_);
                        this.f_19812_ = true;
                        this.m_6853_(false);
                        Random random1 = new Random();
                        int i = random1.nextInt(3);
                        this.setVariant("hurt");
                        ModNetwork.INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> this), (Object)new PlayTtsPayload(this.m_19879_(), "Ouch"));
                        if (i == 0) {
                            this.m_5496_((SoundEvent)ModSounds.IMPACT_0.get(), 1.0f, 1.0f);
                        } else if (i == 1) {
                            this.m_5496_((SoundEvent)ModSounds.IMPACT_1.get(), 1.0f, 1.0f);
                        } else {
                            this.m_5496_((SoundEvent)ModSounds.IMPACT_2.get(), 1.0f, 1.0f);
                        }
                    }
                }, 1);
                ModEvents.schedule(() -> {
                    if (!this.m_213877_()) {
                        this.setVariant(VARIANT_DEFAULT);
                    }
                }, 20);
            }
            this.m_183634_();
        }
        return false;
    }

    protected void m_8099_() {
        super.m_8099_();
        this.f_21345_.m_25352_(1, (Goal)new FollowPlacerGoal(this, 1.25, 8.0f, 3.0f));
        this.f_21345_.m_25352_(2, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 3.0f){

            public boolean m_8036_() {
                if (this.f_25512_.getPersistentData().m_128471_("WasThrown")) {
                    return false;
                }
                return super.m_8036_();
            }
        });
        this.f_21345_.m_25352_(3, (Goal)new RandomLookAroundGoal((Mob)this));
    }

    public void m_8119_() {
        FriendlyValidator.validate();
        FriendlyValidator.validate();
        FriendlyValidator.validate();
        FriendlyValidator.validate();
        FriendlyValidator.validate();
        FriendlyValidator.validate();
        FriendlyValidator.validate();
        Vec3 motionBeforeCollision = this.m_20184_();
        super.m_8119_();
        if (this.m_9236_().f_46443_) {
            double dz;
            this.clientRollAngleO = this.clientRollAngle;
            double dx = this.m_20185_() - this.f_19854_;
            double distanceMoved = Math.sqrt(dx * dx + (dz = this.m_20189_() - this.f_19856_) * dz);
            if (distanceMoved > 0.005) {
                this.clientRollAngle += (float)(distanceMoved * 150.0);
            }
            if (this.clientAnimationTicks > 0) {
                --this.clientAnimationTicks;
            } else if (this.clientAnimationTicks == 0) {
                this.clientAnimationTicks = -1;
                this.setVariant(VARIANT_DEFAULT);
                this.clientIntroDelay = 10;
            }
            if (this.clientIntroDelay > 0) {
                --this.clientIntroDelay;
                if (this.clientIntroDelay == 0) {
                    this.m_9236_().m_7785_(this.m_20185_(), this.m_20186_(), this.m_20189_(), (SoundEvent)ModSounds.INTRODUCTION.get(), this.m_5720_(), 1.0f, 1.0f, false);
                    this.clientIntroTicks = 90;
                }
            }
            if (this.clientIntroTicks > 0) {
                --this.clientIntroTicks;
            } else if (this.clientIntroTicks < 0) {
                this.clientIntroTicks = 0;
            }
        } else {
            Player player;
            if (this.f_19862_) {
                double newX = this.m_20184_().f_82479_;
                double newZ = this.m_20184_().f_82481_;
                boolean bounced = false;
                if (Math.abs(motionBeforeCollision.f_82479_) > 0.1 && Math.abs(newX) < 0.02) {
                    newX = -motionBeforeCollision.f_82479_ * 0.6;
                    bounced = true;
                }
                if (Math.abs(motionBeforeCollision.f_82481_) > 0.1 && Math.abs(newZ) < 0.02) {
                    newZ = -motionBeforeCollision.f_82481_ * 0.6;
                    bounced = true;
                }
                if (bounced) {
                    this.m_20334_(newX, this.m_20184_().f_82480_, newZ);
                    this.f_19812_ = true;
                    Random random1 = new Random();
                    int i = random1.nextInt(3);
                    this.setVariant("hurt");
                    if (i == 0) {
                        this.m_5496_((SoundEvent)ModSounds.IMPACT_0.get(), 1.0f, 1.0f);
                    } else if (i == 1) {
                        this.m_5496_((SoundEvent)ModSounds.IMPACT_1.get(), 1.0f, 1.0f);
                    } else {
                        this.m_5496_((SoundEvent)ModSounds.IMPACT_2.get(), 1.0f, 1.0f);
                    }
                }
            }
            if (this.m_20183_().m_123342_() <= -63) {
                this.m_20334_(0.0, 0.0, 0.0);
                this.f_19812_ = true;
            }
            if ((Integer)this.f_19804_.m_135370_(BOUNCE_START_TICK) > 0 && this.f_19797_ > 100) {
                this.f_19804_.m_135381_(BOUNCE_START_TICK, (Object)-1000);
            }
            this.talkTicks = this.isTalking() ? ++this.talkTicks : 0;
            ServerLevel serverLevel = (ServerLevel)this.m_9236_();
            long currentDay = serverLevel.m_46468_() / 24000L;
            float currentKarma = WorldSpawnData.get((ServerLevel)serverLevel).verityKarma;
            if (currentDay >= (long)((Integer)VerityConfig.DAY_COUNT.get()).intValue() && currentKarma < 9000.0f) {
                Player player2;
                if (((GameRules.BooleanValue)serverLevel.m_7654_().m_129900_().m_46170_(GameRules.f_46140_)).m_46223_() && !serverLevel.m_7654_().m_7035_()) {
                    ((GameRules.BooleanValue)serverLevel.m_7654_().m_129900_().m_46170_(GameRules.f_46140_)).m_46246_(false, serverLevel.m_7654_());
                }
                if (!this.m_213877_() && (player2 = serverLevel.m_45930_((Entity)this, 64.0)) != null && !this.hasTransformed) {
                    this.setVariant("noface");
                    this.transformIntoDemon(player2);
                    this.hasTransformed = true;
                }
            } else if (currentDay >= ModEvents.timeWillSpawn && ModEvents.transformFollowingDay && !this.m_213877_() && (player = serverLevel.m_45930_((Entity)this, 64.0)) != null && !this.hasTransformed) {
                this.transformIntoDemon(player);
                this.setVariant("noface");
                this.hasTransformed = true;
            }
            if (this.animationTicks < 60) {
                ++this.animationTicks;
                if (this.animationTicks == 50) {
                    this.setVariant(VARIANT_DEFAULT);
                }
            }
            if (this.f_19797_ % 40 == 0 && (currentDay = serverLevel.m_46468_() / 24000L) >= (long)((Integer)VerityConfig.DAY_COUNT.get() / 2) && !this.hasTriggeredDay2 && currentKarma < 9000.0f) {
                this.hasTriggeredDay2 = true;
                ((GameRules.BooleanValue)serverLevel.m_46469_().m_46170_(GameRules.f_46134_)).m_46246_(false, serverLevel.m_7654_());
                ArrayList<Entity> entitiesToKill = new ArrayList<Entity>();
                for (Entity entity : serverLevel.m_8583_()) {
                    if (entity instanceof Player || entity instanceof VerityEntity || entity instanceof BoxEntity || entity instanceof VerityDemonEntity || !(entity instanceof LivingEntity)) continue;
                    entitiesToKill.add(entity);
                }
                for (Entity entity : entitiesToKill) {
                    entity.m_6074_();
                }
            }
            if (this.isTalking() && this.talkEndTick > 0 && this.f_19797_ >= this.talkEndTick) {
                this.stopTalking();
            }
        }
    }

    public boolean m_21532_() {
        return true;
    }

    private void transformIntoDemon(Player player) {
    }

    private BlockPos getCreepyDemonSpawnPos(ServerLevel level, BlockPos playerPos) {
        boolean isAboveGround = level.m_45527_(playerPos) || playerPos.m_123342_() >= level.m_5452_(Heightmap.Types.MOTION_BLOCKING, playerPos).m_123342_() - 2;
        int attempts = 40;
        BlockPos verityPos = this.m_20183_();
        for (int i = 0; i < attempts; ++i) {
            int dz;
            int dx = (this.f_19796_.m_188499_() ? 1 : -1) * (this.f_19796_.m_188503_(16) + 16);
            BlockPos checkPos = playerPos.m_7918_(dx, 0, dz = (this.f_19796_.m_188499_() ? 1 : -1) * (this.f_19796_.m_188503_(16) + 16));
            if (checkPos.m_123331_((Vec3i)verityPos) < 256.0) continue;
            if (isAboveGround) {
                BlockPos surfacePos = level.m_5452_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, checkPos);
                if (!level.m_8055_(surfacePos.m_7495_()).m_60804_((BlockGetter)level, surfacePos.m_7495_())) continue;
                return surfacePos;
            }
            for (int dy = -4; dy <= 4; ++dy) {
                BlockPos cavePos = checkPos.m_7918_(0, dy, 0);
                if (!level.m_46859_(cavePos) || !level.m_46859_(cavePos.m_7494_()) || !level.m_8055_(cavePos.m_7495_()).m_60804_((BlockGetter)level, cavePos.m_7495_()) || level.m_45527_(cavePos)) continue;
                return cavePos;
            }
        }
        BlockPos fallbackPos = verityPos.m_7918_(16, 0, 16);
        if (isAboveGround) {
            return level.m_5452_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, fallbackPos);
        }
        return fallbackPos;
    }

    public void startTalking(int durationTicks) {
        if (!this.m_9236_().f_46443_) {
            this.f_19804_.m_135381_(IS_TALKING, (Object)true);
            this.f_19804_.m_135381_(TALK_FRAME, (Object)this.f_19796_.m_188503_(2));
            this.talkTicks = 0;
            this.talkEndTick = durationTicks > 0 ? this.f_19797_ + durationTicks : -1;
        }
    }

    public void stopTalking() {
        if (!this.m_9236_().f_46443_) {
            this.f_19804_.m_135381_(IS_TALKING, (Object)false);
            this.talkTicks = 0;
            this.talkEndTick = -1;
        }
    }

    public boolean m_8077_() {
        return super.m_8077_();
    }

    public boolean m_6052_() {
        return false;
    }

    public boolean isTalking() {
        return (Boolean)this.f_19804_.m_135370_(IS_TALKING);
    }

    public String getVariant() {
        String path = this.getTexturePath();
        if (path == null) {
            return VARIANT_DEFAULT;
        }
        String fileName = path.substring(path.lastIndexOf(47) + 1);
        if (fileName.endsWith(".png")) {
            fileName = fileName.substring(0, fileName.length() - 4);
        }
        return fileName;
    }

    public ResourceLocation getTextureRL() {
        String fileName;
        boolean visuallyTalking;
        String path = this.getTexturePath();
        if (path == null) {
            return new ResourceLocation("verity:textures/entity/happy.png");
        }
        boolean bl = visuallyTalking = this.isTalking() || this.clientIsTalking || this.clientIntroTicks > 0;
        if (!visuallyTalking) {
            return new ResourceLocation(path);
        }
        return new ResourceLocation("verity", "textures/entity/" + (switch (fileName = path.substring(path.lastIndexOf(47) + 1).replace(".png", "")) {
            case VARIANT_DEFAULT -> "happy_talking";
            case "crazy" -> "crazy_talking";
            case "evil" -> "evil_talking";
            case "serious_1", "serious_2", "serious_3" -> "serious_talking";
            default -> fileName;
        }) + ".png");
    }

    public void setVariant(String variant) {
        if (variant == null) {
            variant = VARIANT_DEFAULT;
        }
        if (variant.endsWith(".png")) {
            variant = variant.replace(".png", "");
        }
        if (!VALID_VARIANTS.contains(variant)) {
            int threshold;
            long currentDay = this.m_9236_().m_46468_() / 24000L;
            variant = currentDay >= (long)(threshold = Math.max(1, (Integer)VerityConfig.DAY_COUNT.get() / 2)) ? "evil" : VARIANT_DEFAULT;
        }
        this.f_19804_.m_135381_(TEXTURE_PATH, (Object)("verity:textures/entity/" + variant + ".png"));
    }

    public String getTexturePath() {
        return (String)this.f_19804_.m_135370_(TEXTURE_PATH);
    }

    public void setTexturePath(String path) {
        this.f_19804_.m_135381_(TEXTURE_PATH, (Object)path);
    }

    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        tag.m_128359_("TexturePath", this.getTexturePath());
        tag.m_128379_("HasTriggeredDay2", this.hasTriggeredDay2);
        tag.m_128405_("ConsecutiveBadMessages", this.consecutiveBadMessages);
        tag.m_128379_("HasTransformed", this.hasTransformed);
        if (this.getOwnerUUID().isPresent()) {
            tag.m_128362_("Owner", this.getOwnerUUID().get());
        }
    }

    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        String path = tag.m_128461_("TexturePath");
        if (path == null || path.isBlank() || path.contains("null.png")) {
            path = "verity:textures/entity/happy.png";
        }
        this.setTexturePath(path);
        if (tag.m_128441_("HasTriggeredDay2")) {
            this.hasTriggeredDay2 = tag.m_128471_("HasTriggeredDay2");
        }
        if (tag.m_128441_("ConsecutiveBadMessages")) {
            this.consecutiveBadMessages = tag.m_128451_("ConsecutiveBadMessages");
        }
        if (tag.m_128441_("HasTransformed")) {
            this.hasTransformed = tag.m_128471_("HasTransformed");
        }
        if (tag.m_128403_("Owner")) {
            this.setOwnerUUID(tag.m_128342_("Owner"));
        }
    }

    public boolean m_6673_(DamageSource source) {
        if (source.m_269533_(DamageTypeTags.f_268738_)) {
            return false;
        }
        return !source.m_276093_(DamageTypes.f_268612_) && !source.m_276093_(DamageTypes.f_268659_) && !source.m_276093_(DamageTypes.f_268526_) && !source.m_269533_(DamageTypeTags.f_268745_) && !source.m_276093_(DamageTypes.f_268546_) && !source.m_276093_(DamageTypes.f_268671_);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.m_21183_().m_22268_(Attributes.f_22276_, 20.0).m_22268_(Attributes.f_22279_, 0.25).m_22268_(Attributes.f_22277_, 32.0);
    }

    public Iterable<ItemStack> m_6168_() {
        return Collections.emptyList();
    }

    public ItemStack m_6844_(EquipmentSlot slot) {
        return ItemStack.f_41583_;
    }

    public HumanoidArm m_5737_() {
        return HumanoidArm.RIGHT;
    }

    public void m_8061_(EquipmentSlot slot, ItemStack stack) {
    }

    class FollowPlacerGoal
    extends Goal {
        private final VerityEntity verity;
        private Player owner;
        private final double speedModifier;
        private final float stopDistance;
        private final float startDistance;

        public FollowPlacerGoal(VerityEntity verity, double speed, float start, float stop) {
            this.verity = verity;
            this.speedModifier = speed;
            this.startDistance = start;
            this.stopDistance = stop;
            this.m_7021_(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        public boolean m_8036_() {
            if (!ModEvents.followPlayer) {
                return false;
            }
            Optional<UUID> uuid = this.verity.getOwnerUUID();
            if (uuid.isEmpty()) {
                return false;
            }
            Player player = this.verity.m_9236_().m_46003_(uuid.get());
            if (player == null || player.m_5833_()) {
                return false;
            }
            if (this.verity.m_20280_((Entity)player) < (double)(this.startDistance * this.startDistance)) {
                return false;
            }
            this.owner = player;
            return true;
        }

        public boolean m_8045_() {
            if (this.owner == null || !this.owner.m_6084_() || this.owner.m_5833_() || !ModEvents.followPlayer) {
                return false;
            }
            return this.verity.m_20280_((Entity)this.owner) > (double)(this.stopDistance * this.stopDistance);
        }

        public void m_8056_() {
        }

        public void m_8041_() {
            this.owner = null;
            this.verity.m_21573_().m_26573_();
        }

        public void m_8037_() {
            this.verity.m_21563_().m_24960_((Entity)this.owner, 10.0f, (float)this.verity.m_8132_());
            this.verity.m_21573_().m_5624_((Entity)this.owner, this.speedModifier);
        }
    }
}

