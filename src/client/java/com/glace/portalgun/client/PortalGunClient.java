package com.glace.portalgun.client;

import com.glace.portalgun.PortalGun;
import com.glace.portalgun.client.model.PortalGunMovablesModel;
import com.glace.portalgun.client.render.PortalGunSpecialRenderer;
import com.glace.portalgun.client.render.PortalRenderer;
import com.glace.portalgun.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;

public class PortalGunClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(PortalGunMovablesModel.LAYER_LOCATION, PortalGunMovablesModel::createBodyLayer);
		SpecialModelRenderers.ID_MAPPER.put(PortalGun.id("portal_gun"), PortalGunSpecialRenderer.Unbaked.MAP_CODEC);
		ClientTickEvents.END_CLIENT_TICK.register(LeverHold::tick);
		HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, PortalGun.id("lever"), LeverHold::render);
		EntityRenderers.register(ModEntities.PORTAL, PortalRenderer::new);
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
	}
}