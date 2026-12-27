package com.glace.portalgun;

import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.entity.ModEntities;
import com.glace.portalgun.item.ModItems;
import com.glace.portalgun.network.ModPayloads;
import com.glace.portalgun.sound.ModSounds;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.resources.Identifier;

import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PortalGun implements ModInitializer {
	public static final String MOD_ID = "portal_gun";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModDataComponents.init();
		ModPayloads.init();
		ModSounds.init();
		ModEntities.init();
		ModItems.init();
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output ->
				output.accept(ModItems.PORTAL_GUN));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
