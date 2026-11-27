package com.jupiter2011;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

// Имя "minecraft:iron" и т.п. — используем ванильные текстуры брони, пока нет своих.
public enum SpaceArmor implements ArmorMaterial {
    MASK("minecraft:iron"),
    SHIELD("minecraft:gold");

    private final String name;

    SpaceArmor(String name) { this.name = name; }

    @Override public int getDurabilityForType(ArmorItem.Type type) { return 300; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return 2; }
    @Override public int getEnchantmentValue() { return 10; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.IRON_INGOT); }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return 0f; }
    @Override public float getKnockbackResistance() { return 0f; }
}
