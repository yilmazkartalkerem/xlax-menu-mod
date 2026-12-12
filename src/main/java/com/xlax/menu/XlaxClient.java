package com.xlax.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class XlaxClient implements ClientModInitializer {

    public static final String SITE_URL = "https://xlaxmc.base44.app";
    public static final String WHATSAPP_URL = "https://whatsapp.com/channel/0029VbD7zcVCXC3LTkC21n1I";
    public static final String VERSION = "v1.0.0";
    public static final List<String> CREDITS = List.of("Kurucu: Kertfless", "", "Geliştiriciler: Kertfless / Bibaskanapolion");

    // Renk paleti (sicak kahverengi + turuncu)
    public static final int BG = 0xFF1C1712;
    public static final int EDGE = 0xFF3B3027;
    public static final int GOLD = 0xFFC99A4B;
    public static final int ORANGE = 0xFFF2711C;
    public static final int ORANGE_HOV = 0xFFFF8A3D;
    public static final int ORANGE_EDGE = 0xFFB8500F;
    public static final int BTN = 0xFF2A2219;
    public static final int BTN_HOV = 0xFF372C20;
    public static final int BTN_EDGE = 0xFF4A3D30;
    public static final int HOV_EDGE = 0xFFE0A040;
    public static final int TEXT = 0xFFE9DFD0;
    public static final int TEXT_HOV = 0xFFFFE0A8;
    public static final int MUTED = 0xFF8C7E6C;
    public static final int RED = 0xFFF0707A;

    public enum Look { NORMAL, PRIMARY, DANGER }

    record Label(String text, int x, int y) {}

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof GameMenuScreen)) return;

            Map<ButtonWidget, Look> looks = new LinkedHashMap<>();
            List<ButtonWidget> game = new ArrayList<>();
            ButtonWidget play = null, opts = null, disc = null;

            for (ClickableWidget cw : new ArrayList<>(Screens.getButtons(screen))) {
                if (!(cw instanceof ButtonWidget bw)) {
                    cw.setY(-200);
                    continue;
                }
                switch (keyOf(bw)) {
                    case "menu.returnToGame": play = bw; break;
                    case "menu.returnToMenu":
                    case "menu.disconnect": disc = bw; break;
                    case "menu.options": opts = bw; break;
                    case "menu.sendFeedback":
                    case "menu.reportBugs":
                    case "menu.feedback": bw.setY(-200); break;
                    default: game.add(bw);
                }
            }

            String playerName = (client.player != null) ? client.player.getName().getString() : "Oyuncu";

            int pad = 8, gap = 8;
            int avail = w - 16;
            int leftPW = Math.min(200, avail * 55 / 100);
            int rightPW = Math.min(160, avail - leftPW - gap);
            int total = leftPW + gap + rightPW;
            int x0 = (w - total) / 2;
            int rx0 = x0 + leftPW + gap;
            int leftW = leftPW - 2 * pad;
            int rightW = rightPW - 2 * pad;

            int rows = (game.size() + 1) / 2;
            int hLeft = pad + 32
                    + (game.isEmpty() ? 0 : 12 + rows * 24 + 6)
                    + (opts != null ? 32 : 0) + 8 + 20 + pad;
            int panelH = Math.max(hLeft, 164);
            boolean showLogo = h >= panelH + 52;
            int headH = showLogo ? 40 : 22;
            int py = Math.max(headH + 2, (h - panelH) / 2 + headH / 2);
            int lx = x0 + pad;
            int rx = rx0 + pad;
            int discY = py + panelH - pad - 20;

            List<Label> labels = new ArrayList<>();
            int cy = py + pad;

            if (play != null) {
                place(play, lx, cy, leftW);
                looks.put(play, Look.PRIMARY);
                cy += 32;
            }
            if (!game.isEmpty()) {
                labels.add(new Label("OYUN", lx, cy));
                cy += 12;
                int half = (leftW - 4) / 2;
                for (int i = 0; i < game.size(); i++) {
                    ButtonWidget b = game.get(i);
                    boolean lastOdd = (i == game.size() - 1) && (game.size() % 2 == 1);
                    int bx = lastOdd ? lx : lx + (i % 2) * (half + 4);
                    place(b, bx, cy + (i / 2) * 24, lastOdd ? leftW : half);
                    looks.put(b, Look.NORMAL);
                }
                cy += rows * 24 + 6;
            }
            if (opts != null) {
                labels.add(new Label("AYARLAR", lx, cy));
                cy += 12;
                place(opts, lx, cy, leftW);
                looks.put(opts, Look.NORMAL);
            }
            if (disc != null) {
                place(disc, lx, discY, leftW);
                looks.put(disc, Look.DANGER);
            }

            labels.add(new Label("OYUNCU", rx, py + pad));
            String[] names = {"Mağaza", "Site", "WhatsApp Kanalı"};
            Runnable[] actions = {
                () -> client.setScreen(new XlaxInfoScreen(screen, "Mağaza",
                        List.of("Xlax Mağazası çok yakında!"))),
                () -> openUrl(SITE_URL),
                () -> openUrl(WHATSAPP_URL)
            };
            int ry = py + pad + 52;
            for (int i = 0; i < names.length; i++) {
                final int idx = i;
                ButtonWidget b = ButtonWidget.builder(Text.literal(names[i]), btn -> actions[idx].run())
                        .dimensions(rx, ry, rightW, 20).build();
                Screens.getButtons(screen).add(b);
                looks.put(b, Look.NORMAL);
                ry += 24;
            }
            ButtonWidget credits = ButtonWidget.builder(Text.literal("Yapımcılar"),
                            btn -> client.setScreen(new XlaxInfoScreen(screen, "Yapımcılar", CREDITS)))
                    .dimensions(rx, discY, rightW, 20).build();
            Screens.getButtons(screen).add(credits);
            looks.put(credits, Look.NORMAL);

            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                TextRenderer tr = MinecraftClient.getInstance().textRenderer;

                // ust serit
                ctx.drawTextWithShadow(tr, Text.literal("Oyun duraklatıldı"), x0, py - 16, MUTED);
                if (showLogo) {
                    XlaxLogo.draw(ctx, x0 + total / 2 - XlaxLogo.W / 2, py - XlaxLogo.H - 4);
                } else {
                    Text brand = Text.literal("XLAX").formatted(Formatting.BOLD);
                    ctx.drawTextWithShadow(tr, brand, x0 + total / 2 - tr.getWidth(brand) / 2, py - 16, ORANGE);
                }
                Text back = Text.literal("Oyuna dön");
                int bw2 = tr.getWidth(back);
                ctx.drawTextWithShadow(tr, back, x0 + total - bw2, py - 16, MUTED);
                box(ctx, x0 + total - bw2 - 28, py - 19, 24, 13, BTN_EDGE, BTN);
                ctx.drawTextWithShadow(tr, Text.literal("ESC"), x0 + total - bw2 - 25, py - 16, TEXT);

                // paneller
                box(ctx, x0, py, leftPW, panelH, EDGE, BG);
                box(ctx, rx0, py, rightPW, panelH, EDGE, BG);
                ctx.fill(lx, discY - 6, lx + leftW, discY - 5, EDGE);

                // oyuncu bilgisi
                ctx.drawTextWithShadow(tr, Text.literal(playerName).formatted(Formatting.BOLD), rx, py + pad + 14, TEXT);
                ctx.drawTextWithShadow(tr, Text.literal("Xlax"), rx, py + pad + 26, MUTED);
                Text ver = Text.literal(VERSION);
                ctx.drawTextWithShadow(tr, ver, rx + rightW - tr.getWidth(ver), py + pad, MUTED);
                ctx.fill(rx, py + pad + 40, rx + rightW, py + pad + 41, EDGE);

                for (Label l : labels) {
                    ctx.drawTextWithShadow(tr, Text.literal(l.text()), l.x(), l.y() + 1, GOLD);
                }
                for (Map.Entry<ButtonWidget, Look> e : looks.entrySet()) {
                    skin(ctx, e.getKey(), mx, my, e.getValue());
                }
            });
        });
    }

    /** Kosesi kirik (piksel) cerceveli kutu. */
    public static void box(DrawContext ctx, int x, int y, int w, int h, int edge, int fill) {
        ctx.fill(x + 1, y, x + w - 1, y + h, edge);
        ctx.fill(x, y + 1, x + w, y + h - 1, edge);
        ctx.fill(x + 2, y + 1, x + w - 2, y + h - 1, fill);
        ctx.fill(x + 1, y + 2, x + w - 1, y + h - 2, fill);
    }

    private static void place(ButtonWidget b, int x, int y, int width) {
        b.setX(x);
        b.setY(y);
        b.setWidth(width);
    }

    private static String keyOf(ButtonWidget b) {
        if (b.getMessage().getContent() instanceof TranslatableTextContent tc) {
            return tc.getKey();
        }
        return "";
    }

    public static void skin(DrawContext ctx, ButtonWidget b, int mx, int my, Look look) {
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean hov = b.active && mx >= x && mx < x + w && my >= y && my < y + h;
        int edge, fill, text;
        switch (look) {
            case PRIMARY -> { edge = ORANGE_EDGE; fill = hov ? ORANGE_HOV : ORANGE; text = 0xFFFFFFFF; }
            case DANGER -> { edge = hov ? RED : 0xFF7A3036; fill = hov ? 0xFF3A1A1C : 0xFF281416; text = RED; }
            default -> { edge = hov ? HOV_EDGE : BTN_EDGE; fill = hov ? BTN_HOV : BTN; text = hov ? TEXT_HOV : TEXT; }
        }
        if (!b.active) text = 0xFF6A6055;
        box(ctx, x, y, w, h, edge, fill);
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int ty = y + (h - 8) / 2;
        if (look == Look.PRIMARY) {
            // sol tarafta kucuk ok
            int ay = y + h / 2;
            ctx.fill(x + 9, ay - 4, x + 10, ay + 4, text);
            ctx.fill(x + 10, ay - 3, x + 11, ay + 3, text);
            ctx.fill(x + 11, ay - 2, x + 12, ay + 2, text);
            ctx.fill(x + 12, ay - 1, x + 13, ay + 1, text);
            ctx.drawTextWithShadow(tr, b.getMessage(), x + 20, ty, text);
            box(ctx, x + w - 30, y + (h - 14) / 2, 24, 14, ORANGE_EDGE, 0xFFD9610F);
            ctx.drawTextWithShadow(tr, Text.literal("ESC"), x + w - 27, ty, 0xFFFFFFFF);
        } else {
            ctx.drawTextWithShadow(tr, b.getMessage(), x + 8, ty, text);
        }
    }

    public static void openUrl(String url) {
        try {
            Util.getOperatingSystem().open(URI.create(url));
        } catch (Exception ignored) {
        }
    }
}
