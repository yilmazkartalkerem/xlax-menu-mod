package com.xlax.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class XlaxClient implements ClientModInitializer {

    // Bunlari kendi adreslerinle degistir.
    public static final String SITE_URL = "https://xlaxmc.base44.app";
    public static final String WHATSAPP_URL = "https://whatsapp.com/channel/0029VbD7zcVCXC3LTkC21n1I";

    public static final int GOLD = 0xFFFFC107;
    public static final int DARK = 0xFF161616;
    public static final int PANEL = 0xEE0D0D0D;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof GameMenuScreen)) return;

            int panelW = 118;
            int px = w / 2 + 110;
            if (px + panelW > w - 4) px = w - 4 - panelW;
            if (px < w / 2 + 104) return; // ekran cok dar, panel koyma

            int top = h / 4 + 8;
            int headerH = 22;
            int btnH = 20;
            int gap = 4;

            List<ButtonWidget> buttons = new ArrayList<>();
            String[] names = {"Mağaza", "Site", "WhatsApp Kanalı", "Yapımcılar"};
            Runnable[] actions = {
                () -> client.setScreen(new XlaxInfoScreen(screen, "Mağaza",
                        List.of("Xlax Mağazası çok yakında!"))),
                () -> openUrl(SITE_URL),
                () -> openUrl(WHATSAPP_URL),
                () -> client.setScreen(new XlaxInfoScreen(screen, "Yapımcılar",
                        List.of("Xlax Ekibi", "", "Kurucu: (isim)", "Geliştirici: (isim)")))
            };

            int y = top + headerH + 6;
            for (int i = 0; i < names.length; i++) {
                final int idx = i;
                ButtonWidget b = ButtonWidget.builder(Text.literal(names[i]), btn -> actions[idx].run())
                        .dimensions(px + 6, y, panelW - 12, btnH).build();
                Screens.getButtons(screen).add(b);
                buttons.add(b);
                y += btnH + gap;
            }
            final int panelBottom = y + 2;
            final int fpx = px;

            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                ctx.fill(fpx, top, fpx + panelW, panelBottom, GOLD);
                ctx.fill(fpx + 1, top + 1, fpx + panelW - 1, panelBottom - 1, PANEL);
                ctx.fill(fpx + 1, top + headerH, fpx + panelW - 1, top + headerH + 1, GOLD);
                TextRenderer tr = MinecraftClient.getInstance().textRenderer;
                ctx.drawCenteredTextWithShadow(tr, Text.literal("XLAX"), fpx + panelW / 2, top + 7, GOLD);
                for (ButtonWidget b : buttons) skin(ctx, b, mx, my);
            });
        });
    }

    /** Vanilla butonun ustune sari-siyah gorunum cizer. */
    public static void skin(DrawContext ctx, ButtonWidget b, int mx, int my) {
        int x = b.getX(), y = b.getY(), w = b.getWidth(), h = b.getHeight();
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + h;
        ctx.fill(x, y, x + w, y + h, GOLD);
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, hov ? GOLD : DARK);
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawCenteredTextWithShadow(tr, b.getMessage(), x + w / 2, y + (h - 8) / 2,
                hov ? 0xFF111111 : GOLD);
    }

    public static void openUrl(String url) {
        try {
            Util.getOperatingSystem().open(URI.create(url));
        } catch (Exception ignored) {
        }
    }
}
