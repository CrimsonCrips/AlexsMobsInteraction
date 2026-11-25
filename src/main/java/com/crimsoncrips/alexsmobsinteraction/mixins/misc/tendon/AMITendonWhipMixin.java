package com.crimsoncrips.alexsmobsinteraction.mixins.misc.tendon;

import com.crimsoncrips.alexsmobsinteraction.server.AMITendonGrab;
import com.github.alexthe666.alexsmobs.item.ItemTendonWhip;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = ItemTendonWhip.class, remap = false)
public abstract class AMITendonWhipMixin {

    @WrapOperation(method = "onLeftClick", at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/alexsmobs/item/ItemTendonWhip;launchTendonsAt(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean alexsMobsInteraction$onLeftClick(ItemTendonWhip instance, ItemStack stack, LivingEntity holder, Entity target, Operation<Boolean> original) {
        if (target == null) {
            target = AMITendonGrab.findItemTarget(holder, holder, AMITendonGrab.LAUNCH_RANGE, List.of());
            if (target != null)
                stack.hurtAndBreak(1, holder, breaker -> breaker.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
        return original.call(instance, stack, holder, target);
    }
}
