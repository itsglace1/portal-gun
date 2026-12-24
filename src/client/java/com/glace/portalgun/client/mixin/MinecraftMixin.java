package com.glace.portalgun.client.mixin;

import com.glace.portalgun.client.LeverHold;
import com.glace.portalgun.item.custom.PortalGunItem;
import com.glace.portalgun.network.ShootPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {


    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    public void startUseItem(CallbackInfo ci) {
        Minecraft self = (Minecraft) (Object) this;
        if(self.player != null && PortalGunItem.isHolding(self.player)) {
            if(!LeverHold.active) {
                LeverHold.start(self.player);
            }
            ci.cancel();
        }
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    public void startAttack(CallbackInfoReturnable<Boolean> cir) {
        Minecraft self = (Minecraft) (Object) this;
        if(self.player != null && PortalGunItem.isHolding( self.player)) {
            if(!LeverHold.active) {
                ClientPlayNetworking.send(new ShootPayload());
            }
            cir.setReturnValue(false);
        }

    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    public void continueAttack(CallbackInfo ci) {
        Minecraft self = (Minecraft) (Object) this;
        if(self.player != null && PortalGunItem.isHolding(self.player)) {
            ci.cancel();
        }
    }
}
