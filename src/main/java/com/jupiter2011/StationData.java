package com.jupiter2011;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/** Центры построенных станций в измерении (пол станции = y центра). */
public class StationData extends SavedData {
    private final List<BlockPos> stations = new ArrayList<>();

    public static StationData get(ServerLevel l) {
        return l.getDataStorage().computeIfAbsent(StationData::load, StationData::new, "jupiter2011_stations");
    }

    public static StationData load(CompoundTag t) {
        StationData d = new StationData();
        for (long v : t.getLongArray("s")) d.stations.add(BlockPos.of(v));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        t.putLongArray("s", stations.stream().mapToLong(BlockPos::asLong).toArray());
        return t;
    }

    public void add(BlockPos p) { stations.add(p.immutable()); setDirty(); }
    public List<BlockPos> all() { return stations; }

    public boolean inside(BlockPos p) {
        int r = SpaceUtil.R;
        for (BlockPos s : stations) {
            if (Math.abs(p.getX() - s.getX()) <= r && Math.abs(p.getZ() - s.getZ()) <= r
                    && p.getY() >= s.getY() && p.getY() <= s.getY() + 5) return true;
        }
        return false;
    }
}
