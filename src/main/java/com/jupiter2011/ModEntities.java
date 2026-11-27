package com.jupiter2011;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, JupiterMod.MODID);

    public static final RegistryObject<EntityType<KeyEntity>> KEY = ENTITIES.register("key_monster",
            () -> EntityType.Builder.of(KeyEntity::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.2f).clientTrackingRange(8)
                    .build(JupiterMod.MODID + ":key_monster"));
}
