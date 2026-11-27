package com.jupiter2011;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public class SpaceUtil {
    /** Половина стороны станции (станция 15x15). */
    public static final int R = 7;

    public static int countFuel(Player p) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (s.is(ModItems.ROCKET_FUEL.get())) n += s.getCount();
        return n;
    }

    private static void takeFuel(Player p, int n) {
        for (ItemStack s : p.getInventory().items) {
            if (n <= 0) break;
            if (s.is(ModItems.ROCKET_FUEL.get())) {
                int t = Math.min(n, s.getCount());
                s.shrink(t);
                n -= t;
            }
        }
    }

    private static void msg(ServerPlayer sp, String text, boolean chat) {
        sp.displayClientMessage(Component.literal(text), !chat);
    }

    /** dest: 0 — Земля, иначе Planet.values()[dest-1]. */
    public static void travel(ServerPlayer sp, int dest) {
        MinecraftServer server = sp.server;
        Planet planet = dest <= 0 ? null : Planet.values()[dest - 1];
        ServerLevel target = planet == null ? server.overworld() : server.getLevel(planet.key);
        if (target == null) {
            msg(sp, "Измерение не найдено (датапак мода не загрузился)", false);
            return;
        }
        if (target == sp.serverLevel()) {
            msg(sp, "Вы уже здесь", false);
            return;
        }
        int cost = planet == null ? 1 : planet.fuel;
        if (!sp.isCreative()) {
            int have = countFuel(sp);
            if (have < cost) {
                msg(sp, "Не хватает ракетного топлива: нужно " + cost + ", есть " + have, false);
                return;
            }
            takeFuel(sp, cost);
        }

        if (planet == Planet.JUPITER) {
            buildShip(target);
            sp.teleportTo(target, 0.5, 101, 0.5, 0f, 0f);
            giveGear(sp);
            spawnKeys(target, 25);
            msg(sp, "Орбита Юпитера... Они идут. Держитесь!", true);
            return;
        }

        if (planet != null && planet.isOrbit) {
            StationData sd = StationData.get(target);
            if (!sd.all().isEmpty()) {
                BlockPos s = sd.all().get(0);
                target.getChunk(s);
                sp.teleportTo(target, s.getX() + 0.5, s.getY() + 1, s.getZ() + 0.5, sp.getYRot(), sp.getXRot());
            } else {
                buildPad(target);
                sp.teleportTo(target, 0.5, 101, 0.5, sp.getYRot(), sp.getXRot());
                msg(sp, "Орбита пуста. Встань на площадку и поставь набор станции (ПКМ по блоку).", true);
            }
            return;
        }

        int x = 0, z = 0;
        if (planet == null) {
            BlockPos s = target.getSharedSpawnPos();
            x = s.getX();
            z = s.getZ();
        }
        target.getChunk(x >> 4, z >> 4);
        int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        sp.teleportTo(target, x + 0.5, y + 1, z + 0.5, sp.getYRot(), sp.getXRot());
    }

    /** Маленькая посадочная площадка на пустой орбите. */
    public static void buildPad(ServerLevel l) {
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++)
                l.setBlock(new BlockPos(x, 100, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
    }

    /** Станция 15x15: пол, стеклянные стены и крыша, шлюз-проём, освещение. Пол = y центра. */
    public static void buildStation(ServerLevel l, BlockPos c) {
        for (int dx = -R; dx <= R; dx++) {
            for (int dz = -R; dz <= R; dz++) {
                boolean edge = Math.abs(dx) == R || Math.abs(dz) == R;
                l.setBlock(c.offset(dx, 0, dz),
                        edge ? Blocks.WHITE_CONCRETE.defaultBlockState() : Blocks.IRON_BLOCK.defaultBlockState(), 3);
                for (int dy = 1; dy <= 4; dy++) {
                    boolean solid = dy == 4 || edge;
                    l.setBlock(c.offset(dx, dy, dz),
                            solid ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        // шлюз (проём 1x2) на южной стене
        l.setBlock(c.offset(0, 1, R), Blocks.AIR.defaultBlockState(), 3);
        l.setBlock(c.offset(0, 2, R), Blocks.AIR.defaultBlockState(), 3);
        // освещение
        int o = R - 1;
        for (int sx : new int[]{-o, 0, o})
            for (int sz : new int[]{-o, 0, o})
                l.setBlock(c.offset(sx, 3, sz), Blocks.SEA_LANTERN.defaultBlockState(), 3);
    }

    /** Платформа-корабль 21x21 со стеклянными стенами. */
    public static void buildShip(ServerLevel l) {
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                l.setBlock(new BlockPos(x, 100, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
                boolean edge = Math.abs(x) == 10 || Math.abs(z) == 10;
                for (int y = 101; y <= 104; y++) {
                    l.setBlock(new BlockPos(x, y, z),
                            edge ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    public static void giveGear(ServerPlayer sp) {
        boolean hasGun = false;
        for (ItemStack s : sp.getInventory().items) if (s.is(ModItems.PISTOL.get())) hasGun = true;
        if (!hasGun) sp.addItem(new ItemStack(ModItems.PISTOL.get()));
        sp.addItem(new ItemStack(ModItems.BULLET.get(), 48));
    }

    public static void spawnKeys(ServerLevel l, int n) {
        RandomSource r = l.random;
        for (int i = 0; i < n; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double rad = 6 + r.nextDouble() * 3;
            KeyEntity k = ModEntities.KEY.get().create(l);
            if (k == null) continue;
            k.moveTo(Math.cos(a) * rad + 0.5, 101, Math.sin(a) * rad + 0.5, r.nextFloat() * 360f, 0f);
            l.addFreshEntity(k);
        }
    }
}
