package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.github.alexthe666.alexsmobs.entity.EntityGrizzlyBear;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;

public class AMIUrsa {

    private static final ResourceLocation HEALTH_BOOST = AlexsMobsInteraction.prefix("ursa_health");
    private static final ResourceLocation DAMAGE_BOOST = AlexsMobsInteraction.prefix("ursa_damage");
    private static final double HEALTH_MULTIPLIER = 2.0D;
    private static final double DAMAGE_MULTIPLIER = 0.75D;

    private static final int FLURRY_DURATION = AMIUtils.seconds(1);
    private static final int FLURRY_COOLDOWN = AMIUtils.seconds(10);
    private static final int FLURRY_HIT_INTERVAL = AMIUtils.seconds(0.2F);
    private static final int FLURRY_HITS = 4;

    private static final float ENRAGE_HEALTH = 0.3F;
    private static final int ENRAGE_DURATION = AMIUtils.seconds(15);
    private static final float ENRAGE_DAMAGE_TAKEN = 0.2F;

    private static final int SWIPE_DECAY_DELAY = AMIUtils.seconds(5);
    private static final int SWIPE_DECAY_INTERVAL = AMIUtils.seconds(1);

    public static boolean isUrsa(Entity entity) {
        return entity instanceof EntityGrizzlyBear grizzlyBear && AMIAttachments.getData(grizzlyBear, AMIAttachments.URSA);
    }

    public static boolean isEnraged(Entity entity) {
        return isUrsa(entity) && AMIAttachments.getData(entity, AMIAttachments.URSA_ENRAGE_TIME) > 0;
    }

    public static void tick(EntityGrizzlyBear grizzlyBear) {
        if (grizzlyBear.level().isClientSide)
            return;
        boolean ursa = AMIAttachments.getData(grizzlyBear, AMIAttachments.URSA);
        if (applyModifier(grizzlyBear.getAttribute(Attributes.MAX_HEALTH), HEALTH_BOOST, HEALTH_MULTIPLIER, ursa) && ursa) {
            grizzlyBear.setHealth(grizzlyBear.getMaxHealth());
        }
        applyModifier(grizzlyBear.getAttribute(Attributes.ATTACK_DAMAGE), DAMAGE_BOOST, DAMAGE_MULTIPLIER, ursa);
        if (!ursa)
            return;

        int enrageTime = AMIAttachments.getData(grizzlyBear, AMIAttachments.URSA_ENRAGE_TIME);
        if (enrageTime > 0) {
            AMIAttachments.setData(grizzlyBear, AMIAttachments.URSA_ENRAGE_TIME, enrageTime - 1);
        }

        tickFlurry(grizzlyBear);
    }

    private static void tickFlurry(EntityGrizzlyBear grizzlyBear) {
        LivingEntity target = grizzlyBear.getTarget();
        int flurryTime = AMIAttachments.getData(grizzlyBear, AMIAttachments.URSA_FLURRY_TIME);
        if (flurryTime > 0) {
            AMIAttachments.setData(grizzlyBear, AMIAttachments.URSA_FLURRY_TIME, flurryTime - 1);
            int animationTick = grizzlyBear.getAnimationTick();
            if (grizzlyBear.getAnimation() == EntityGrizzlyBear.ANIMATION_MAUL && target != null && inReach(grizzlyBear, target)
                    && animationTick > 0 && animationTick % FLURRY_HIT_INTERVAL == 0 && animationTick <= FLURRY_HIT_INTERVAL * FLURRY_HITS) {
                grizzlyBear.doHurtTarget(target);
            }
            return;
        }

        int cooldown = AMIAttachments.getData(grizzlyBear, AMIAttachments.URSA_FLURRY_COOLDOWN);
        if (cooldown > 0) {
            AMIAttachments.setData(grizzlyBear, AMIAttachments.URSA_FLURRY_COOLDOWN, cooldown - 1);
        } else if (target != null && target.isAlive() && grizzlyBear.getControllingPassenger() == null && inReach(grizzlyBear, target)
                && grizzlyBear.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
            grizzlyBear.setAnimation(EntityGrizzlyBear.ANIMATION_MAUL);
            AMIAttachments.setData(grizzlyBear, AMIAttachments.URSA_FLURRY_TIME, FLURRY_DURATION);
            AMIAttachments.setData(grizzlyBear, AMIAttachments.URSA_FLURRY_COOLDOWN, FLURRY_COOLDOWN);
            grizzlyBear.playSound(SoundEvents.POLAR_BEAR_WARNING, 2.0F, 0.7F);
        }
    }

    private static boolean inReach(EntityGrizzlyBear grizzlyBear, LivingEntity target) {
        return grizzlyBear.distanceTo(target) < target.getBbWidth() + grizzlyBear.getBbWidth() + 2.5F;
    }

    private static boolean applyModifier(AttributeInstance attribute, ResourceLocation id, double amount, boolean present) {
        if (attribute == null)
            return false;
        UUID uuid = UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
        if (present && attribute.getModifier(uuid) == null) {
            attribute.addPermanentModifier(new AttributeModifier(uuid, id.toString(), amount, AttributeModifier.Operation.MULTIPLY_BASE));
            return true;
        }
        if (!present && attribute.getModifier(uuid) != null) {
            attribute.removeModifier(uuid);
        }
        return false;
    }

    public static void onUrsaDamaged(EntityGrizzlyBear grizzlyBear) {
        if (!grizzlyBear.isAlive() || AMIAttachments.getData(grizzlyBear, AMIAttachments.URSA_ENRAGED) || grizzlyBear.getHealth() > grizzlyBear.getMaxHealth() * ENRAGE_HEALTH)
            return;
        AMIAttachments.setData(grizzlyBear, AMIAttachments.URSA_ENRAGED, true);
        AMIAttachments.setData(grizzlyBear, AMIAttachments.URSA_ENRAGE_TIME, ENRAGE_DURATION);
        for (MobEffectInstance effect : new ArrayList<>(grizzlyBear.getActiveEffects())) {
            if (isHarmful(effect)) {
                grizzlyBear.removeEffect(effect.getEffect());
            }
        }
        grizzlyBear.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.6F);
        if (grizzlyBear.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ANGRY_VILLAGER, grizzlyBear.getX(), grizzlyBear.getY(1.0D), grizzlyBear.getZ(), 12, 1.0D, 0.5D, 1.0D, 0);
        }
    }

    public static float enragedDamage(float amount) {
        return amount * ENRAGE_DAMAGE_TAKEN;
    }

    public static boolean isHarmful(MobEffectInstance effect) {
        return effect.getEffect().getCategory() == MobEffectCategory.HARMFUL;
    }

    public static void addSwipe(LivingEntity target) {
        AMIAttachments.setData(target, AMIAttachments.SWIPES, AMIAttachments.getData(target, AMIAttachments.SWIPES) + 1);
        AMIAttachments.setData(target, AMIAttachments.SWIPE_DELAY, SWIPE_DECAY_DELAY);
    }

    public static void tickSwipes(LivingEntity living) {
        if (living.level().isClientSide || !AMIAttachments.hasData(living, AMIAttachments.SWIPES))
            return;
        int swipes = AMIAttachments.getData(living, AMIAttachments.SWIPES);
        if (swipes <= 0)
            return;
        int delay = AMIAttachments.getData(living, AMIAttachments.SWIPE_DELAY);
        if (delay > 0) {
            AMIAttachments.setData(living, AMIAttachments.SWIPE_DELAY, delay - 1);
        } else {
            AMIAttachments.setData(living, AMIAttachments.SWIPES, swipes - 1);
            AMIAttachments.setData(living, AMIAttachments.SWIPE_DELAY, SWIPE_DECAY_INTERVAL);
        }
    }
}
