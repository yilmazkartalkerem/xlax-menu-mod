package com.xlax.menu;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/**
 * Xlax logosu. Ana logo sabit, iki kupa ayri parca olarak yavasca
 * (farkli fazlarda) yukari asagi hareket eder.
 * Dosyalar: assets/xlaxmenu/textures/gui/{logo,cup_left,cup_right}.png
 */
public final class XlaxLogo {
    public static final Identifier LOGO      = Identifier.of("xlaxmenu", "textures/gui/logo.png");
    public static final Identifier CUP_LEFT  = Identifier.of("xlaxmenu", "textures/gui/cup_left.png");
    public static final Identifier CUP_RIGHT = Identifier.of("xlaxmenu", "textures/gui/cup_right.png");

    // Piksel boyutlari (dosyalarin gercek boyutu)
    private static final int LOGO_TW = 230, LOGO_TH = 124;
    private static final int CUP_TW = 64,  CUP_TH = 70;
    // Kupalarin logo icindeki konumu (piksel)
    private static final int CUPL_X = 4,   CUPL_Y = 49;
    private static final int CUPR_X = 162, CUPR_Y = 49;

    // Ekranda kaplayacagi boyut (GUI birimi) - buyuk logo. Daha buyuk/kucuk icin SCALE'i degistir.
    private static final float SCALE = 0.75f;
    public static final int W = Math.round(LOGO_TW * SCALE); // ~173
    public static final int H = Math.round(LOGO_TH * SCALE); // ~93

    // Hareket ayarlari
    private static final float AMPLITUDE = 3.0f;       // piksel (yukari-asagi mesafe)
    private static final double PERIOD_L = 3200.0;     // ms (sol kupa)
    private static final double PERIOD_R = 4100.0;     // ms (sag kupa) - farkli hiz
    private static final double PHASE_R  = 1.7;        // sag kupa farkli zamanda baslar

    private XlaxLogo() {}

    /** (x, y) logonun sol-ust kosesi. */
    public static void draw(DrawContext ctx, int x, int y) {
        double t = Util.getMeasuringTimeMs();
        float dyL = (float) Math.sin(t / PERIOD_L * Math.PI * 2.0) * AMPLITUDE;
        float dyR = (float) Math.sin(t / PERIOD_R * Math.PI * 2.0 + PHASE_R) * AMPLITUDE;

        // 1) Ana logo
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0f, 0f, W, H, LOGO_TW, LOGO_TH, LOGO_TW, LOGO_TH);

        // 2) Kupalar
        drawCup(ctx, CUP_LEFT,  x, y, CUPL_X, CUPL_Y, dyL);
        drawCup(ctx, CUP_RIGHT, x, y, CUPR_X, CUPR_Y, dyR);
    }

    private static void drawCup(DrawContext ctx, Identifier tex, int x, int y, int px, int py, float dy) {
        int cw = Math.round(CUP_TW * SCALE);
        int ch = Math.round(CUP_TH * SCALE);
        int cx = x + Math.round(px * SCALE);
        int cy = y + Math.round(py * SCALE);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(0f, dy * SCALE);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, cx, cy, 0f, 0f, cw, ch, CUP_TW, CUP_TH, CUP_TW, CUP_TH);
        ctx.getMatrices().popMatrix();
    }
}
