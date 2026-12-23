package com.glace.portalgun.network;

import com.glace.portalgun.PortalGun;
import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.component.PortalGunData;
import com.glace.portalgun.item.ModItems;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ModPayloads {


    public static void init() { //https://www.youtube.com/watch?v=ukyC7pu6WmM
        PayloadTypeRegistry.serverboundPlay().register(SetModePayload.TYPE, SetModePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SetModePayload.TYPE, (payload, context) -> {
           Player player = context.player();
            ItemStack itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
            if(!itemStack.is(ModItems.PORTAL_GUN)) {
                return;
            }
            if(payload.mode() < 0 || payload.mode() > 2) {
                return;
            }
            PortalGunData data = itemStack.get(ModDataComponents.GUN_DATA);
            itemStack.set(ModDataComponents.GUN_DATA, data.withMode(payload.mode()));
            PortalGun.LOGGER.info("portal man" + payload.mode());
        });
    }
}
