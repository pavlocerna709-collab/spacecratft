package com.jupiter2011;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Клиент выбрал пункт назначения на карте. */
public class TravelPacket {
    private final int dest;

    public TravelPacket(int dest) { this.dest = dest; }

    public static void encode(TravelPacket p, FriendlyByteBuf b) { b.writeVarInt(p.dest); }
    public static TravelPacket decode(FriendlyByteBuf b) { return new TravelPacket(b.readVarInt()); }

    public static void handle(TravelPacket p, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer sp = ctx.get().getSender();
            if (sp == null || p.dest < 0 || p.dest > Planet.values().length) return;
            boolean has = sp.isCreative();
            for (ItemStack s : sp.getInventory().items) if (s.is(ModItems.CAPSULE.get())) has = true;
            if (!has) {
                sp.displayClientMessage(Component.literal("Нужна капсула в инвентаре"), true);
                return;
            }
            SpaceUtil.travel(sp, p.dest);
        });
        ctx.get().setPacketHandled(true);
    }
}
