package com.crimsoncrips.alexsmobsinteraction.server.goal;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.github.alexthe666.alexsmobs.entity.EntityCockroach;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.w3c.dom.Entity;


public class AMISurroundEntity extends AMIFollowNearestGoal {



    public AMISurroundEntity(EntityCockroach mob) {
        super(mob, LivingEntity.class, 15, 1.2,living -> {
            return AMIUtils.getWorshiping(mob) instanceof EntityCockroach asmon && (asmon.getLastHurtByMob() == living || (living instanceof EntityCockroach assimilateTarget && AMIUtils.getWorshiping(assimilateTarget) == null && !(AMIAttachments.getData(assimilateTarget, AMIAttachments.IS_GOD)) && asmon.getLastHurtByMob() == null));
        });
    }

    @Override
    public boolean canUse() {
        return super.canUse() && !AMIAttachments.getData(mob, AMIAttachments.IS_GOD) && AMIUtils.getWorshiping(mob) instanceof EntityCockroach;
    }

    @Override
    public void tick() {
        var target = getTarget();
        if (target != null && !mob.isLeashed()) {
            mob.getLookControl().setLookAt(target, 10.0F, (float) this.mob.getMaxHeadXRot());
            navigation.moveTo(target, speedModifier);
            if (mob.distanceTo(target) < 1){
                if(mob.getRandom().nextDouble() < 0.5 && !(target instanceof EntityCockroach)){
                    target.hurt(mob.damageSources().mobAttack(mob), 0.8F);
                }
                target.knockback(0.3F, target.getX() - mob.getX(), target.getZ() - mob.getZ());
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, AMIUtils.seconds(1.5F), 0));
                if (target instanceof EntityCockroach possibleAssimilate && AMIUtils.getWorshiping(possibleAssimilate) == null && !(AMIAttachments.getData(possibleAssimilate, AMIAttachments.IS_GOD))){
                    AMIUtils.makeServant(possibleAssimilate, AMIUtils.getWorshiping(mob));
                }
            }
        } else {
            navigation.stop();
        }
    }

}