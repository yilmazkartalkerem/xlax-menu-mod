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

    // Dosyalarin gercek piksel boyutlari
    public static final int TEX_W = 230, TEX_H = 124;
    private static final int CUP_TW = 64, CUP_TH = 70;
    // Kupalarin logo icindeki konumu (piksel)
    private static final int CUPL_X = 4,   CUPL_Y = 49;
    private static final int CUPR_X = 162, CUPR_Y = 49;

    /** Varsayilan buyuklsuk. Daha buyuk/kucuk logo icin bu sayiyi degistir. */
    public static final float DEFAULT_SCALE = 0.75f;

    public static int width(float scale)  { return Math.round(TEX_W * scale); }
    public static int height(float scale) { return Math.round(TEX_H * scale); }

    public static final int W = width(DEFAULT_SCALE);
    public static final int H = height(DEFAULT_SCALE);

    // Hareket ayarlari
    private static final float AMPLITUDE = 3.0f;     // piksel (yukari-asagi mesafe)
    private static final double PERIOD_L = 3200.0;   // ms (sol kupa)
    private static final double PERIOD_R = 4100.0;   // ms (sag kupa) - farkli hiz
    private static final double PHASE_R  = 1.7;      // sag kupa farkli zamanda baslar

    private XlaxLogo() {}

    public static void draw(DrawContext ctx, int x, int y) {
        draw(ctx, x, y, DEFAULT_SCALE);
    }

    /** (x, y) logonun sol-ust kosesi. */
    public static void draw(DrawContext ctx, int x, int y, float scale) {
        double t = Util.getMeasuringTimeMs();
        float dyL = (float) Math.sin(t / PERIOD_L * Math.PI * 2.0) * AMPLITUDE;
        float dyR = (float) Math.sin(t / PERIOD_R * Math.PI * 2.0 + PHASE_R) * AMPLITUDE;

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) x, (float) y);
        ctx.getMatrices().scale(scale, scale);

        // 1) Ana logo
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0f, 0f, TEX_W, TEX_H, TEX_W, TEX_H, TEX_W, TEX_H);

        // 2) Kupalar
        drawCup(ctx, CUP_LEFT,  CUPL_X, CUPL_Y, dyL);
        drawCup(ctx, CUP_RIGHT, CUPR_X, CUPR_Y, dyR);

        ctx.getMatrices().popMatrix();
    }

    private static void drawCup(DrawContext ctx, Identifier tex, int px, int py, float dy) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(0f, dy);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, px, py, 0f, 0f, CUP_TW, CUP_TH, CUP_TW, CUP_TH, CUP_TW, CUP_TH);
        ctx.getMatrices().popMatrix();
    }
}
