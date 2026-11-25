package com.crimsoncrips.alexsmobsinteraction.mixins.mobs.capuchin;

import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.List;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.github.alexthe666.alexsmobs.entity.EntityCapuchinMonkey;
import com.github.alexthe666.alexsmobs.entity.EntityTossedItem;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;


@Mixin(EntityCapuchinMonkey.class)
public abstract class AMICapuchinMixin extends TamableAnimal {


    protected AMICapuchinMixin(EntityType<? extends TamableAnimal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Shadow public abstract boolean hasDart();


    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/alexsmobs/entity/EntityTossedItem;shoot(DDDFF)V"))
    private void alexsMobsInteraction$tick(CallbackInfo ci, @Local EntityTossedItem tossedItem) {
        if (!Objects.equals(AMIAttachments.getData(this, AMIAttachments.POTION_ID), "")){
            AMIAttachments.setData(tossedItem, AMIAttachments.POTION_ID, AMIAttachments.getData(this, AMIAttachments.POTION_ID));
            AMIAttachments.setData(tossedItem, AMIAttachments.POTION_LEVEL, AMIAttachments.getData(this, AMIAttachments.POTION_LEVEL));
        }
    }


    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void alexsMobsInteraction$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.getItem() instanceof PotionItem && this.hasDart() && AlexsMobsInteraction.COMMON_CONFIG.DART_EFFECTS_ENABLED.get()) {
            if(applyPotion(itemStack)){
                this.gameEvent(GameEvent.ENTITY_INTERACT);
                this.playSound(SoundEvents.BOTTLE_EMPTY);
                this.usePlayerItem(player, hand, itemStack);
                ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                if(!player.addItem(bottle) && !player.isCreative()){
                    itemStack.hurtAndBreak(1, player, breaker -> breaker.broadcastBreakEvent(hand));
                    player.drop(bottle, false);
                }
                player.swing(hand);
                AMIUtils.awardAdvancement(player,"dart_effect","dart_effect");
                cir.setReturnValue(InteractionResult.sidedSuccess(this.level().isClientSide));
            }
        }
    }

    @Inject(method = "mobInteract", at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/alexsmobs/entity/EntityCapuchinMonkey;setDart(Z)V",ordinal = 1, remap = false))
    private void alexsMobsInteraction$mobInteract2(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        resetPotion();
    }

    public void resetPotion() {
        AMIAttachments.setData(this, AMIAttachments.POTION_ID, "");
        AMIAttachments.setData(this, AMIAttachments.POTION_LEVEL, 0);
    }

    public boolean applyPotion(ItemStack potion){
        if(PotionUtils.getPotion(potion) == Potions.WATER){
            resetPotion();
            return true;
        }else{
            List<MobEffectInstance> effects = PotionUtils.getMobEffects(potion);
            if(!effects.isEmpty()){
                MobEffectInstance fx = effects.get(0);
                ResourceLocation potionId = ForgeRegistries.MOB_EFFECTS.getKey(fx.getEffect());
                if(potionId != null){
                    AMIAttachments.setData(this, AMIAttachments.POTION_ID, potionId.toString());
                    AMIAttachments.setData(this, AMIAttachments.POTION_LEVEL, fx.getAmplifier());
                    return true;
                }
            }
        }
        return false;
    }
}
