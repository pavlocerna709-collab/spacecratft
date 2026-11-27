package com.jupiter2011;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public enum Planet {
    //            id            oxygen heat jump fuel orbit
    MOON("moon", true, 0, 2, 2, false),
    MARS("mars", true, 1, 1, 4, false),
    VENUS("venus", true, 2, 0, 4, false),
    JUPITER("jupiter", false, 0, 0, 8, false), // корабль с воздухом
    EARTH_ORBIT("earth_orbit", true, 0, 1, 1, true),
    MOON_ORBIT("moon_orbit", true, 0, 1, 2, true),
    MARS_ORBIT("mars_orbit", true, 0, 1, 3, true),
    VENUS_ORBIT("venus_orbit", true, 0, 1, 3, true);

    public final String id;
    public final boolean needsOxygen;
    public final int heatTier;
    public final int jumpAmp;
    public final int fuel;
    public final boolean isOrbit;
    public final ResourceKey<Level> key;

    Planet(String id, boolean needsOxygen, int heatTier, int jumpAmp, int fuel, boolean isOrbit) {
        this.id = id;
        this.needsOxygen = needsOxygen;
        this.heatTier = heatTier;
        this.jumpAmp = jumpAmp;
        this.fuel = fuel;
        this.isOrbit = isOrbit;
        this.key = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(JupiterMod.MODID, id));
    }

    public static Planet of(ResourceKey<Level> k) {
        for (Planet p : values()) if (p.key.equals(k)) return p;
        return null;
    }
}
