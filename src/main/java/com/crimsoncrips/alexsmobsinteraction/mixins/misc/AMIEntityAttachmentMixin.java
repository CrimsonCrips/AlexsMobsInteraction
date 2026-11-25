package com.crimsoncrips.alexsmobsinteraction.mixins.misc;

import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.crimsoncrips.alexsmobsinteraction.server.attachment.AttachmentHolder;
import com.crimsoncrips.alexsmobsinteraction.server.attachment.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

@Mixin(Entity.class)
public abstract class AMIEntityAttachmentMixin implements AttachmentHolder {

    @Unique
    private Map<AttachmentType<?>, Object> alexsMobsInteraction$attachments;

    @Override
    public Map<AttachmentType<?>, Object> alexsMobsInteraction$getAttachments(boolean create) {
        if (alexsMobsInteraction$attachments == null && create) {
            alexsMobsInteraction$attachments = new HashMap<>();
        }
        return alexsMobsInteraction$attachments;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void alexsMobsInteraction$saveWithoutId(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        AMIAttachments.save((Entity) (Object) this, tag);
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void alexsMobsInteraction$load(CompoundTag tag, CallbackInfo ci) {
        AMIAttachments.load((Entity) (Object) this, tag);
    }
}
