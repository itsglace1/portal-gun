package com.glace.portalgun.sound;

import com.glace.portalgun.PortalGun;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class ModSounds {
    public static final SoundEvent PORTAL_OPEN = Registry.register(BuiltInRegistries.SOUND_EVENT, PortalGun.id("portal_open"), SoundEvent.createVariableRangeEvent(PortalGun.id("portal_open")));
    public static final SoundEvent PORTAL_PASS = Registry.register(BuiltInRegistries.SOUND_EVENT, PortalGun.id("portal_pass"), SoundEvent.createVariableRangeEvent(PortalGun.id("portal_pass")));
    public static final SoundEvent PORTAL_CLOSE = Registry.register(BuiltInRegistries.SOUND_EVENT, PortalGun.id("portal_close"), SoundEvent.createVariableRangeEvent(PortalGun.id("portal_close")));

    public static void init() {

    }
}
