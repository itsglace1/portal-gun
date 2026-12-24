package com.glace.portalgun.entity;

import com.glace.portalgun.PortalGun;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    public static final ResourceKey<EntityType<?>> entityTypeResourceKey = ResourceKey.create(Registries.ENTITY_TYPE, PortalGun.id("portal"));
    public static final EntityType<PortalEntity> PORTAL = Registry.register(BuiltInRegistries.ENTITY_TYPE, entityTypeResourceKey, EntityType.Builder.of(PortalEntity::new, MobCategory.MISC).sized(2f, 3f).clientTrackingRange(8).build(entityTypeResourceKey));

    public static void init() {

    }
}
