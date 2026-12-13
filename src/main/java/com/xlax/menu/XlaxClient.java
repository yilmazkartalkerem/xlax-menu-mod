package com.xlax.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class XlaxClient implements ClientModInitializer {

    public static final String SITE_URL = "https://xlaxmc.base44.app";
    public static final String WHATSAPP_URL = "https://whatsapp.com/channel/0029VbD7zcVCXC3LTkC21n1I";
    public static final String VERSION = "v1.0.1";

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

    /** Logonun alt kismi kac GUI birimi paneller (ve "Oyuna Don" butonu) arkasina girsin. */
    private static final int LOGO_OVERLAP = 12;

    // Ana menu arka plan videosu: 161 kare, 10 kare/sn, her sayfada 16 kare (4x4), kare 480x270
    private static final int BG_FRAMES = 161;
    private static final int BG_FPS = 10;
    private static final Identifier[] BG_SHEETS = new Identifier[11];
    static {
        for (int i = 0; i < BG_SHEETS.length; i++) {
            BG_SHEETS[i] = Identifier.of("xlaxmenu", "textures/gui/bg/sheet_" + i + ".png");
        }
    }

    public enum Look { NORMAL, PRIMARY, ACCENT, DANGER }

    record Label(String text, int x, int y) {}

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof XlaxInfoScreen) return;
            if (screen instanceof DeathScreen) {
                themeDeathScreen(screen);
                return;
            }
            if (screen instanceof TitleScreen) {
                themeTitleScreen(screen, w, h);
                return;
            }
            if (screen instanceof OptionsScreen) {
                themeOptionsScreen(client, screen, w, h);
                return;
            }
            if (!(screen instanceof GameMenuScreen)) {
                if (!themeSimpleScreen(screen, w, h)) {
                    themeGenericScreen(screen);
                }
                return;
            }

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

            // Logo: yer yetmiyorsa kendini kucultur, cok darsa yerine "XLAX" yazisi cikar
            float logoScale = XlaxLogo.DEFAULT_SCALE;
            int availAbove = h - panelH - 12;
            int needAbove = XlaxLogo.height(logoScale) - LOGO_OVERLAP + 4;
            if (availAbove < needAbove) {
                logoScale = (availAbove - 4 + LOGO_OVERLAP) / (float) XlaxLogo.TEX_H;
            }
            final float ls = logoScale;
            final boolean showLogo = ls >= 0.4f;
            int headH = showLogo ? XlaxLogo.height(ls) - LOGO_OVERLAP + 4 : 22;
            int py = Math.max(headH + 2, (h - panelH) / 2 + headH / 2);
            int lx = x0 + pad;
            int rx = rx0 + pad;
            int discY = py + panelH - pad - 20;

            final int lw = showLogo ? XlaxLogo.width(ls) : 0;
            final int lh = showLogo ? XlaxLogo.height(ls) : 0;
            final int logoX = x0 + total / 2 - lw / 2;
            final int logoY = py - lh + LOGO_OVERLAP;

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
                () -> client.setScreen(XlaxInfoScreen.message(screen, "MAĞAZA",
                        "Çok yakında", "Xlax Mağazası şu an hazırlanıyor.")),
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
                            btn -> client.setScreen(XlaxInfoScreen.credits(screen)))
                    .dimensions(rx, discY, rightW, 20).build();
            Screens.getButtons(screen).add(credits);
            looks.put(credits, Look.NORMAL);

            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                TextRenderer tr = MinecraftClient.getInstance().textRenderer;

                // ust serit: yanlardaki yazilar logoya carpmiyorsa cizilir
                Text paused = Text.literal("Oyun duraklatıldı");
                if (!showLogo || x0 + tr.getWidth(paused) + 6 < logoX) {
                    ctx.drawTextWithShadow(tr, paused, x0, py - 16, MUTED);
                }
                Text back = Text.literal("Oyuna dön");
                int bw2 = tr.getWidth(back);
                int chipLeft = x0 + total - bw2 - 28;
                if (!showLogo || chipLeft > logoX + lw + 6) {
                    ctx.drawTextWithShadow(tr, back, x0 + total - bw2, py - 16, MUTED);
                    box(ctx, chipLeft, py - 19, 24, 13, BTN_EDGE, BTN);
                    ctx.drawTextWithShadow(tr, Text.literal("ESC"), chipLeft + 3, py - 16, TEXT);
                }

                // logo (paneller ve butonlardan ONCE cizilir -> onlarin arkasinda kalir)
                if (showLogo) {
                    XlaxLogo.draw(ctx, logoX, logoY, ls);
                } else {
                    Text brand = Text.literal("XLAX").formatted(Formatting.BOLD);
                    ctx.drawTextWithShadow(tr, brand, x0 + total / 2 - tr.getWidth(brand) / 2, py - 16, ORANGE);
                }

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
                    skin(ctx, e.getKey(), mx, my, e.getValue(), false);
                }
            });
        });
    }

    /** Duz yazili dugme mi? (Minecraft 1.21.11 dugmeleri ButtonWidget'in alt sinifi; ikonlu kare dugmeler 20 genislikte). */
    private static boolean isPlainButton(ClickableWidget cw) {
        return cw instanceof ButtonWidget && cw.getWidth() > 20;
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

    private static String keyOf(ClickableWidget b) {
        if (b.getMessage().getContent() instanceof TranslatableTextContent tc) {
            return tc.getKey();
        }
        return "";
    }

    public static void skin(DrawContext ctx, ClickableWidget b, int mx, int my, Look look, boolean center) {
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean hov = b.active && mx >= x && mx < x + w && my >= y && my < y + h;
        int edge, fill, text;
        switch (look) {
            case PRIMARY, ACCENT -> { edge = ORANGE_EDGE; fill = hov ? ORANGE_HOV : ORANGE; text = 0xFFFFFFFF; }
            case DANGER -> { edge = hov ? RED : 0xFF7A3036; fill = hov ? 0xFF3A1A1C : 0xFF281416; text = RED; }
            default -> { edge = hov ? HOV_EDGE : BTN_EDGE; fill = hov ? BTN_HOV : BTN; text = hov ? TEXT_HOV : TEXT; }
        }
        if (!b.active) text = 0xFF6A6055;
        box(ctx, x, y, w, h, edge, fill);
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int ty = y + (h - 8) / 2;
        if (center) {
            ctx.drawCenteredTextWithShadow(tr, b.getMessage(), x + w / 2, ty, text);
        } else if (look == Look.PRIMARY) {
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

    /** Kaydirma cubugu (ornegin Gorus Acisi). frac = 0..1 doluluk. */
    private static void skinSlider(DrawContext ctx, ClickableWidget b, int mx, int my, double frac) {
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean hov = b.active && mx >= x && mx < x + w && my >= y && my < y + h;
        box(ctx, x, y, w, h, hov ? HOV_EDGE : BTN_EDGE, hov ? BTN_HOV : BTN);
        double f = Math.max(0, Math.min(1, frac));
        int fw = (int) ((w - 8) * f);
        if (fw > 0) {
            ctx.fill(x + 3, y + 3, x + 3 + fw, y + h - 3, 0xFF7A3E12);
        }
        ctx.fill(x + 3 + fw - 1, y + 2, x + 3 + fw + 2, y + h - 2, hov ? ORANGE_HOV : ORANGE);
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawCenteredTextWithShadow(tr, b.getMessage(), x + w / 2, y + (h - 8) / 2, hov ? TEXT_HOV : TEXT);
    }

    /** Zorluk kilidi dugmesi (kucuk kare, icinde asma kilit). */
    private static void skinLock(DrawContext ctx, ClickableWidget b, int mx, int my, boolean locked) {
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean hov = b.active && mx >= x && mx < x + w && my >= y && my < y + h;
        box(ctx, x, y, w, h, hov ? HOV_EDGE : BTN_EDGE, hov ? BTN_HOV : BTN);
        int c = !b.active ? 0xFF6A6055 : (hov ? TEXT_HOV : (locked ? ORANGE : TEXT));
        int cx = x + w / 2, cy = y + h / 2;
        ctx.fill(cx - 4, cy - 1, cx + 5, cy + 5, c);          // govde
        ctx.fill(cx - 3, cy - 5, cx - 2, cy - 1, c);          // sol halka
        ctx.fill(cx - 3, cy - 5, cx + 3, cy - 4, c);          // ust halka
        if (locked) {
            ctx.fill(cx + 2, cy - 5, cx + 3, cy - 1, c);      // sag halka (kapali)
        } else {
            ctx.fill(cx + 2, cy - 5, cx + 3, cy - 3, c);      // sag halka (acik)
        }
    }

    private static final Set<String> ACCENT_KEYS = Set.of(
            "lanServer.start", "gui.done", "gui.yes", "gui.proceed", "selectWorld.create");

    /** Tum ekrani kaplayan, bitince basa saran arka plan videosu. */
    private static void drawVideoBackground(DrawContext ctx, int sw, int sh) {
        long ms = Util.getMeasuringTimeMs();
        int frame = (int) ((ms * BG_FPS / 1000L) % BG_FRAMES);
        int sheet = frame / 16, idx = frame % 16;
        int iw = 476, ih = 266; // karenin icinden 2'ser piksel pay birakilir (komsu kareye tasmasin)
        float screenAspect = (float) sw / sh;
        float cellAspect = (float) iw / ih;
        int rw, rh;
        if (screenAspect >= cellAspect) {
            rw = iw;
            rh = Math.max(1, Math.round(iw / screenAspect));
        } else {
            rh = ih;
            rw = Math.max(1, Math.round(ih * screenAspect));
        }
        int u = (idx % 4) * 480 + 2 + (iw - rw) / 2;
        int v = (idx / 4) * 270 + 2 + (ih - rh) / 2;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, BG_SHEETS[sheet], 0, 0, (float) u, (float) v,
                sw, sh, rw, rh, 1920, 1080);
        ctx.fill(0, 0, sw, sh, 0x66000000); // yazilar okunsun diye hafif karart
    }

    /** Olum ekrani: sol ust kosegen cikan cizgiler yavasca doner. */
    private static void themeDeathScreen(Screen screen) {
        ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
            int sw = s.width, sh = s.height;
            ctx.fill(0, 0, sw, sh, 0x40180A06);
            double t = Util.getMeasuringTimeMs() / 1000.0;
            float range = (float) (Math.PI / 2 + 0.2);
            int count = 8;
            float gap = range / count;
            float base = (float) (t * 0.05); // yavas donus
            int len = (int) Math.hypot(sw, sh) + 20;
            for (int i = 0; i < count; i++) {
                float a = ((base + i * gap) % range) - 0.1f;
                boolean thick = (i % 2 == 0);
                int wdt = thick ? 4 : 2;
                int col = thick ? 0x40F2711C : 0x30FFB070;
                ctx.getMatrices().pushMatrix();
                ctx.getMatrices().rotate(a);
                ctx.fill(0, -wdt / 2, len, wdt - wdt / 2, col);
                ctx.getMatrices().popMatrix();
            }
        });
        themeGenericScreen(screen);
    }

    /**
     * Ana menu: Minecraft'in orijinal ana menusunun uzerine tamamen kendi
     * tasarimimizi cizer (koyu zemin, logo, kahverengi-turuncu dugmeler).
     */
    private static void themeTitleScreen(Screen screen, int sw, int sh) {
        List<ButtonWidget> menu = new ArrayList<>();
        List<ClickableWidget> hide = new ArrayList<>();
        for (ClickableWidget cw : new ArrayList<>(Screens.getButtons(screen))) {
            if (!isPlainButton(cw)) {
                hide.add(cw); // dil / erisilebilirlik gibi ikonlu dugmeleri gizle
                continue;
            }
            ButtonWidget b = (ButtonWidget) cw;
            if (keyOf(b).equals("menu.online")) {
                hide.add(b); // Realms dugmesini gizle
                continue;
            }
            menu.add(b);
        }
        if (menu.isEmpty()) return; // hicbir sey bulunamazsa orijinal menuye dokunma
        for (ClickableWidget cw : hide) cw.setY(-200);
        menu.sort(Comparator.comparingInt(ButtonWidget::getY));

        final float ls = Math.min(1.0f, (sh * 0.34f) / XlaxLogo.TEX_H);
        final boolean showLogo = ls >= 0.35f;
        final int lw = showLogo ? XlaxLogo.width(ls) : 0;
        final int lh = showLogo ? XlaxLogo.height(ls) : 0;
        int btnW = Math.min(200, sw - 40);
        int btnH = 20, gap = 4;
        int blockH = menu.size() * (btnH + gap) - gap;
        int headH = showLogo ? lh + 16 : 30;
        int top = Math.max(8, (sh - (headH + blockH)) / 2);
        final int logoX = (sw - lw) / 2;
        final int logoY = top;
        int by = top + headH;

        Map<ButtonWidget, Look> looks = new LinkedHashMap<>();
        for (int i = 0; i < menu.size(); i++) {
            ButtonWidget b = menu.get(i);
            b.setX((sw - btnW) / 2);
            b.setY(by + i * (btnH + gap));
            b.setWidth(btnW);
            Look look = i == 0 ? Look.PRIMARY
                    : (keyOf(b).equals("menu.quit") ? Look.DANGER : Look.NORMAL);
            looks.put(b, look);
        }

        try {
            for (Identifier id : BG_SHEETS) MinecraftClient.getInstance().getTextureManager().getTexture(id);
        } catch (Exception ignored) {
        }

        ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
            TextRenderer tr = MinecraftClient.getInstance().textRenderer;
            drawVideoBackground(ctx, sw, sh);
            ctx.fill(0, 0, sw, 3, ORANGE);
            ctx.fill(0, sh - 3, sw, sh, ORANGE);

            if (showLogo) {
                XlaxLogo.draw(ctx, logoX, logoY, ls);
            } else {
                Text brand = Text.literal("XLAX").formatted(Formatting.BOLD);
                ctx.drawTextWithShadow(tr, brand, sw / 2 - tr.getWidth(brand) / 2, top + 8, ORANGE);
            }

            Text left = Text.literal("Xlax MC  " + VERSION);
            Text right = Text.literal("Minecraft 1.21.11");
            ctx.drawTextWithShadow(tr, left, 8, sh - 16, MUTED);
            ctx.drawTextWithShadow(tr, right, sw - tr.getWidth(right) - 8, sh - 16, MUTED);

            for (Map.Entry<ButtonWidget, Look> e : looks.entrySet()) {
                skin(ctx, e.getKey(), mx, my, e.getValue(), true);
            }
        });
    }

    /**
     * ESC > Ayarlar ekranini ayni kahverengi-turuncu temayla yeniden boyar.
     * Dugmelerin islevi degismez, sadece gorunum ve yerlesim.
     */
    private static void themeOptionsScreen(MinecraftClient client, Screen screen, int sw, int sh) {
        List<ClickableWidget> ws = new ArrayList<>();
        for (ClickableWidget cw : new ArrayList<>(Screens.getButtons(screen))) {
            if (cw instanceof TextWidget) {
                cw.setY(-200); // orijinal "Ayarlar" basligini gizle
                continue;
            }
            if (cw.getY() < 0) continue;
            ws.add(cw);
        }
        if (ws.size() < 4) return;

        ws.sort(Comparator.<ClickableWidget>comparingInt(ClickableWidget::getY)
                .thenComparingInt(ClickableWidget::getX));

        // satirlari bul
        List<Integer> rowYs = new ArrayList<>();
        for (ClickableWidget cw : ws) {
            if (!rowYs.contains(cw.getY())) rowYs.add(cw.getY());
        }
        int rowCount = rowYs.size();
        int doneRow = -1;
        for (ClickableWidget cw : ws) {
            if (keyOf(cw).equals("gui.done")) doneRow = rowYs.indexOf(cw.getY());
        }

        int minX = Integer.MAX_VALUE, maxX = 0;
        for (ClickableWidget cw : ws) {
            minX = Math.min(minX, cw.getX());
            maxX = Math.max(maxX, cw.getX() + cw.getWidth());
        }

        // yeni yerlesim: ilk satir (gorus acisi / zorluk) ustte, digerleri 24'er aralikla
        int contentH = 20 + (rowCount > 1 ? 6 + (rowCount - 1) * 24 : 0)
                + (doneRow > 0 ? 6 : 0);
        int panelH = 34 + contentH + 14;
        if (panelH > sh - 8) return; // ekran cok kucukse orijinali birak

        final int px = minX - 14;
        final int pw = (maxX - minX) + 28;
        final int top = Math.max(6, (sh - panelH) / 2);
        int contentTop = top + 34;

        Map<ClickableWidget, Look> looks = new LinkedHashMap<>();
        for (ClickableWidget cw : ws) {
            int r = rowYs.indexOf(cw.getY());
            int ny = contentTop + (r == 0 ? 0 : 26 + (r - 1) * 24 + (doneRow > 0 && r == doneRow ? 6 : 0));
            cw.setY(ny);
            looks.put(cw, ACCENT_KEYS.contains(keyOf(cw)) ? Look.ACCENT : Look.NORMAL);
        }

        final Text title = Text.literal(screen.getTitle().getString()
                .toUpperCase(Locale.forLanguageTag("tr-TR"))).formatted(Formatting.BOLD);
        final int fPanelH = panelH;

        ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
            TextRenderer tr = MinecraftClient.getInstance().textRenderer;
            box(ctx, px, top, pw, fPanelH, EDGE, BG);
            ctx.drawTextWithShadow(tr, title, px + 14, top + 11, ORANGE);
            ctx.fill(px + 1, top + 26, px + pw - 1, top + 27, EDGE);
            for (Map.Entry<ClickableWidget, Look> e : looks.entrySet()) {
                ClickableWidget cw = e.getKey();
                if (cw instanceof SliderWidget) {
                    double fov = client.options.getFov().getValue();
                    skinSlider(ctx, cw, mx, my, (fov - 30.0) / 80.0);
                } else if (cw.getWidth() == 20 && cw.getHeight() == 20) {
                    boolean locked = client.world != null
                            && client.world.getLevelProperties().isDifficultyLocked();
                    skinLock(ctx, cw, mx, my, locked);
                } else {
                    skin(ctx, cw, mx, my, e.getValue(), true);
                }
            }
        });
    }

    /**
     * Sadece dugmelerden olusan basit menuleri (ornegin "Yerel Agda Paylas")
     * ayni kahverengi-turuncu tema ile cizer. Karmasik ekranlara dokunmaz.
     */
    private static boolean themeSimpleScreen(Screen screen, int sw, int sh) {
        List<ClickableWidget> btns = new ArrayList<>();
        for (ClickableWidget cw : Screens.getButtons(screen)) {
            if (cw instanceof TextWidget) continue;
            if (isPlainButton(cw) || cw instanceof CyclingButtonWidget<?>) {
                if (cw.getY() >= 0) btns.add(cw);
            } else {
                return false; // slider, yazi kutusu, liste vb. varsa dokunma
            }
        }
        if (btns.size() < 2 || btns.size() > 14) return false;

        int minX = Integer.MAX_VALUE, maxX = 0, minY = Integer.MAX_VALUE, maxY = 0;
        Map<ClickableWidget, Look> looks = new LinkedHashMap<>();
        for (ClickableWidget cw : btns) {
            minX = Math.min(minX, cw.getX());
            maxX = Math.max(maxX, cw.getX() + cw.getWidth());
            minY = Math.min(minY, cw.getY());
            maxY = Math.max(maxY, cw.getY() + cw.getHeight());
            looks.put(cw, ACCENT_KEYS.contains(keyOf(cw)) ? Look.ACCENT : Look.NORMAL);
        }
        final int px = minX - 14;
        final int pw = (maxX - minX) + 28;
        final int top = Math.max(6, Math.min(minY - 34, 38));
        final int ph = Math.min(sh - 6, maxY + 14) - top;
        final Text title = screen.getTitle().copy().formatted(Formatting.BOLD);

        ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
            TextRenderer tr = MinecraftClient.getInstance().textRenderer;
            box(ctx, px, top, pw, ph, EDGE, BG);
            ctx.drawTextWithShadow(tr, title, px + 14, top + 11, ORANGE);
            ctx.fill(px + 1, top + 26, px + pw - 1, top + 27, EDGE);
            for (Map.Entry<ClickableWidget, Look> e : looks.entrySet()) {
                skin(ctx, e.getKey(), mx, my, e.getValue(), true);
            }
        });
        return true;
    }

    /**
     * Diger tum ekranlar (ana menu, dunya listesi, olum ekrani vb.):
     * duz dugmeleri ve secenek dugmelerini ayni temayla boyar.
     * Listeler, kaydirma cubuklari ve yazi kutulari henuz orijinal gorunumde kalir.
     */
    private static void themeGenericScreen(Screen screen) {
        ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
            for (ClickableWidget cw : new ArrayList<>(Screens.getButtons(s))) {
                if (!cw.visible || cw.getY() < 0 || cw instanceof TextWidget) continue;
                if (isPlainButton(cw) || cw instanceof CyclingButtonWidget<?>) {
                    skin(ctx, cw, mx, my,
                            ACCENT_KEYS.contains(keyOf(cw)) ? Look.ACCENT : Look.NORMAL, true);
                }
            }
        });
    }

    public static void openUrl(String url) {
        try {
            Util.getOperatingSystem().open(URI.create(url));
        } catch (Exception ignored) {
        }
    }
}
