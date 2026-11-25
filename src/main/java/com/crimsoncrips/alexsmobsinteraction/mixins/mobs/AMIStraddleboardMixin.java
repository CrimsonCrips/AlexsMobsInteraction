package com.crimsoncrips.alexsmobsinteraction.mixins.mobs;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.datagen.loottables.AMILootTables;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.github.alexthe666.alexsmobs.entity.EntityStraddleboard;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;


@Mixin(EntityStraddleboard.class)
public abstract class AMIStraddleboardMixin extends Entity {


    public AMIStraddleboardMixin(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Shadow
    private Player returnToPlayer;

    @Override
    protected void onBelowWorld() {
        if (!this.level().isClientSide && AlexsMobsInteraction.COMMON_CONFIG.STRADDLE_SCAVENGE_ENABLED.get() && returnToPlayer != null && returnToPlayer.isAlive() && returnToPlayer.level() == this.level()) {
            AMIUtils.giveLoot(AMILootTables.SCAVENGE_STRADDLEBOARD, returnToPlayer);
        }
        super.onBelowWorld();
    }
}
