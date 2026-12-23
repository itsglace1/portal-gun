package com.glace.portalgun.client;

import com.glace.portalgun.PortalGun;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public class PortalGunClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(LeverHold::tick);
		HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, PortalGun.id("lever"), LeverHold::render);
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
	}
}