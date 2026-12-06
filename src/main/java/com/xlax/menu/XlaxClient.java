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
    public static final List<String> CREDITS = List.of("Kurucu: Kertfless", "", "Geliştiriciler: Kertfless / Bibaskanapolion");

    public static final int GOLD = 0xFFFFC107;
    public static final int BG = 0xFF101010;
    public static final int EDGE = 0xFF2C2C2C;
    public static final int BTN = 0xFF1B1B1B;
    public static final int BTN_EDGE = 0xFF353535;
    public static final int TEXT = 0xFFE8E8E8;
    public static final int MUTED = 0xFF8A8A8A;
    public static final int RED = 0xFFE5484D;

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

            int pad = 10, gap = 10;
            int leftW = Math.min(170, (w - 2 * pad - gap) * 11 / 20);
            int rightW = Math.min(150, (w - 2 * pad - gap) * 9 / 20);
            int total = pad * 2 + leftW + gap + rightW;
            int x0 = (w - total) / 2;

            int rows = (game.size() + 1) / 2;
            int hLeft = 30 + (play != null ? 34 : 0)
                    + (game.isEmpty() ? 0 : 12 + rows * 24 + 6)
                    + (opts != null ? 36 : 0) + 8 + 20 + pad;
            int panelH = Math.max(hLeft, 152);
            int y0 = Math.max(4, (h - panelH) / 2);
            int lx = x0 + pad;
            int rx = lx + leftW + gap;
            int discY = y0 + panelH - pad - 20;

            List<Label> labels = new ArrayList<>();
            int cy = y0 + 30;

            if (play != null) {
                place(play, lx, cy, leftW);
                looks.put(play, Look.PRIMARY);
                cy += 34;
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

            labels.add(new Label("XLAX", rx, y0 + 30));
            String[] names = {"Mağaza", "Site", "WhatsApp Kanalı"};
            Runnable[] actions = {
                () -> client.setScreen(new XlaxInfoScreen(screen, "Mağaza",
                        List.of("Xlax Mağazası çok yakında!"))),
                () -> openUrl(SITE_URL),
                () -> openUrl(WHATSAPP_URL)
            };
            int ry = y0 + 42;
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
                ctx.fill(x0, y0, x0 + total, y0 + panelH, EDGE);
                ctx.fill(x0 + 1, y0 + 1, x0 + total - 1, y0 + panelH - 1, BG);
                ctx.fill(x0 + 1, y0 + 26, x0 + total - 1, y0 + 27, EDGE);
                ctx.fill(rx - gap / 2, y0 + 32, rx - gap / 2 + 1, y0 + panelH - pad, EDGE);

                ctx.drawTextWithShadow(tr, Text.literal("XLAX").formatted(Formatting.BOLD), x0 + pad, y0 + 10, GOLD);
                Text paused = Text.literal("Oyun duraklatıldı");
                ctx.drawTextWithShadow(tr, paused, x0 + total - pad - tr.getWidth(paused), y0 + 10, MUTED);

                for (Label l : labels) {
                    ctx.drawTextWithShadow(tr, Text.literal(l.text()), l.x(), l.y() + 1, GOLD);
                }
                for (Map.Entry<ButtonWidget, Look> e : looks.entrySet()) {
                    skin(ctx, e.getKey(), mx, my, e.getValue());
                }
            });
        });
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
            case PRIMARY -> { edge = GOLD; fill = hov ? 0xFFFFD54F : GOLD; text = 0xFF111111; }
            case DANGER -> { edge = hov ? RED : 0xFF5A2A2E; fill = hov ? 0xFF3A1A1C : 0xFF241214; text = RED; }
            default -> { edge = hov ? GOLD : BTN_EDGE; fill = hov ? 0xFF262626 : BTN; text = hov ? GOLD : TEXT; }
        }
        if (!b.active) text = 0xFF6A6A6A;
        ctx.fill(x, y, x + w, y + h, edge);
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawCenteredTextWithShadow(tr, b.getMessage(), x + w / 2, y + (h - 8) / 2, text);
        if (look == Look.PRIMARY) {
            ctx.drawTextWithShadow(tr, Text.literal("ESC"), x + w - tr.getWidth("ESC") - 6, y + (h - 8) / 2, 0xFF6B5200);
        }
    }

    public static void openUrl(String url) {
        try {
            Util.getOperatingSystem().open(URI.create(url));
        } catch (Exception ignored) {
        }
    }
}
