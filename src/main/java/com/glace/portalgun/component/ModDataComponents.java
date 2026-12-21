package com.glace.portalgun.component;

import com.glace.portalgun.PortalGun;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModDataComponents {
    public static final DataComponentType<PortalGunData> GUN_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, PortalGun.id("gun_data"), DataComponentType.<PortalGunData>builder().persistent(PortalGunData.CODEC).networkSynchronized(PortalGunData.STREAM_CODEC).build());

    public static void init() {

    }


    
}
