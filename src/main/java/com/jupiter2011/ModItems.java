package com.jupiter2011;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, JupiterMod.MODID);

    public static final RegistryObject<Item> OXYGEN_TANK = ITEMS.register("oxygen_tank",
            () -> new OxygenTankItem(new Item.Properties().durability(600)));
    public static final RegistryObject<Item> OXYGEN_TUBE = ITEMS.register("oxygen_tube",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> OXYGEN_MASK = ITEMS.register("oxygen_mask",
            () -> new ArmorItem(SpaceArmor.MASK, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> HEAT_SHIELD_1 = ITEMS.register("heat_shield_1",
            () -> new HeatShieldItem(1, new Item.Properties()));
    public static final RegistryObject<Item> HEAT_SHIELD_2 = ITEMS.register("heat_shield_2",
            () -> new HeatShieldItem(2, new Item.Properties()));
    public static final RegistryObject<Item> BULLET = ITEMS.register("bullet",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PISTOL = ITEMS.register("pistol",
            () -> new PistolItem(new Item.Properties().durability(500)));
    public static final RegistryObject<Item> CAPSULE = ITEMS.register("capsule",
            () -> new CapsuleItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> ROCKET_FUEL = ITEMS.register("rocket_fuel",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> STATION_KIT = ITEMS.register("station_kit",
            () -> new StationKitItem(new Item.Properties().stacksTo(4)));
    public static final RegistryObject<Item> KEY_SPAWN_EGG = ITEMS.register("key_monster_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.KEY, 0x8a8a8a, 0xe0b82a, new Item.Properties()));

    public static final RegistryObject<Item> SOLAR_PANEL = ITEMS.register("solar_panel",
            () -> new BlockItem(ModBlocks.SOLAR_PANEL.get(), new Item.Properties()));
    public static final RegistryObject<Item> CABLE = ITEMS.register("cable",
            () -> new BlockItem(ModBlocks.CABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TEMP_REGULATOR = ITEMS.register("temperature_regulator",
            () -> new BlockItem(ModBlocks.TEMP_REGULATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> OXYGEN_COLLECTOR = ITEMS.register("oxygen_collector",
            () -> new BlockItem(ModBlocks.OXYGEN_COLLECTOR.get(), new Item.Properties()));
}
