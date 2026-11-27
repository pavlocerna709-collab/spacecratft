package com.jupiter2011;

import net.minecraft.world.item.ArmorItem;

public class HeatShieldItem extends ArmorItem {
    public final int tier;

    public HeatShieldItem(int tier, Properties props) {
        super(SpaceArmor.SHIELD, ArmorItem.Type.CHESTPLATE, props);
        this.tier = tier;
    }
}
