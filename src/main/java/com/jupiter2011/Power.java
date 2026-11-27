package com.jupiter2011;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

public class Power {
    /** Регулятор работает, если к нему (напрямую или цепочкой кабелей) подключена солнечная панель под открытым небом. */
    public static boolean powered(Level level, BlockPos start) {
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        BlockPos s0 = start.immutable();
        seen.add(s0);
        queue.add(s0);
        while (!queue.isEmpty() && seen.size() < 200) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (!seen.add(n)) continue;
                BlockState st = level.getBlockState(n);
                if (st.is(ModBlocks.SOLAR_PANEL.get())) {
                    if (level.canSeeSky(n.above())) return true;
                } else if (st.is(ModBlocks.CABLE.get())) {
                    queue.add(n);
                }
            }
        }
        return false;
    }
}
