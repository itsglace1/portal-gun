package com.glace.portalgun.item;

import com.glace.portalgun.PortalGun;
import com.glace.portalgun.component.ModDataComponents;
import com.glace.portalgun.component.PortalGunData;
import com.glace.portalgun.item.custom.PortalGunItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {


    public static final Item PORTAL_GUN = registerItem("portal_gun", PortalGunItem::new, new Item.Properties().stacksTo(1).component(ModDataComponents.GUN_DATA, PortalGunData.DEFAULT));



    public static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
        ResourceKey<Item> itemResourceKey = ResourceKey.create(Registries.ITEM, PortalGun.id(name));
        props.setId(itemResourceKey);
        Item item = Registry.register(BuiltInRegistries.ITEM, PortalGun.id(name), factory.apply(props));
        return item;
    }

    public static void init() {

    }
}
