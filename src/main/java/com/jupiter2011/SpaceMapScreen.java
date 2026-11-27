package com.jupiter2011;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Карта космоса: клик по небесному телу — лететь (нужна капсула и топливо). */
public class SpaceMapScreen extends Screen {
    private record Node(int dest, String name, float fx, float fy, int r, int color) { }

    // dest: 0 Земля, 1 Луна, 2 Марс, 3 Венера, 4 Юпитер, 5..8 орбиты Земли/Луны/Марса/Венеры
    private static final Node[] NODES = {
            new Node(3, "Венера", 0.26f, 0.34f, 9, 0xE3B45A),
            new Node(8, "Орбита Венеры", 0.18f, 0.22f, 4, 0x9ad0ff),
            new Node(0, "Земля", 0.40f, 0.62f, 10, 0x3A7BD5),
            new Node(5, "Орбита Земли", 0.32f, 0.76f, 4, 0x9ad0ff),
            new Node(1, "Луна", 0.50f, 0.72f, 6, 0xBBBBBB),
            new Node(6, "Орбита Луны", 0.58f, 0.84f, 4, 0x9ad0ff),
            new Node(2, "Марс", 0.64f, 0.38f, 8, 0xD9582B),
            new Node(7, "Орбита Марса", 0.72f, 0.24f, 4, 0x9ad0ff),
            new Node(4, "Юпитер", 0.87f, 0.52f, 20, 0xC9A27A),
    };
    private static final int[][] LINKS = {{0, 5}, {0, 1}, {1, 6}, {2, 7}, {3, 8}};

    public SpaceMapScreen() { super(Component.literal("Карта космоса")); }

    @Override public boolean isPauseScreen() { return false; }

    private Node find(int dest) {
        for (Node n : NODES) if (n.dest == dest) return n;
        return null;
    }

    private static void circle(GuiGraphics g, int cx, int cy, int r, int argb) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(r * r - dy * dy);
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, argb);
        }
    }

    private static int cost(int dest) { return dest == 0 ? 1 : Planet.values()[dest - 1].fuel; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(font, "Карта космоса  [Ь]", width / 2, 10, 0xFFFFFF);

        circle(g, (int) (width * 0.07f), height / 2, 22, 0xFFFFCC33);
        g.drawCenteredString(font, "Солнце", (int) (width * 0.07f), height / 2 + 28, 0xAAAAAA);

        for (int[] l : LINKS) {
            Node a = find(l[0]), b = find(l[1]);
            for (int i = 0; i <= 16; i++) {
                float t = i / 16f;
                int x = (int) ((a.fx + (b.fx - a.fx) * t) * width);
                int y = (int) ((a.fy + (b.fy - a.fy) * t) * height);
                g.fill(x, y, x + 2, y + 2, 0x66FFFFFF);
            }
        }

        Node hover = null;
        for (Node n : NODES) {
            int x = (int) (n.fx * width), y = (int) (n.fy * height);
            boolean hov = Math.hypot(mx - x, my - y) <= n.r + 4;
            if (hov) hover = n;
            circle(g, x, y, n.r + (hov ? 2 : 0), 0xFF000000 | n.color);
            g.drawCenteredString(font, n.name, x, y + n.r + 5, hov ? 0xFFFF55 : 0xFFFFFF);
        }

        Planet here = Planet.of(Minecraft.getInstance().level.dimension());
        String hereName = here == null ? "Земля" : CapsuleItem.NAMES[here.ordinal() + 1];
        g.drawString(font, "Вы здесь: " + hereName, 10, height - 34, 0xAAAAAA);
        g.drawString(font, "Топлива: " + SpaceUtil.countFuel(Minecraft.getInstance().player), 10, height - 22, 0xFFDD55);
        g.drawString(font, "Нужна капсула в инвентаре. ЛКМ по телу — лететь.", 10, height - 10, 0x777777);

        if (hover != null) {
            g.renderTooltip(font, Component.literal(hover.name + " — топливо: " + cost(hover.dest)), mx, my);
        }
        super.render(g, mx, my, pt);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Node n : NODES) {
            int x = (int) (n.fx * width), y = (int) (n.fy * height);
            if (Math.hypot(mx - x, my - y) <= n.r + 4) {
                Net.CHANNEL.sendToServer(new TravelPacket(n.dest));
                onClose();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ModKeys.MAP.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
