package com.xlax.menu;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/** Xlax logosu (assets/xlaxmenu/textures/gui/logo.png). */
public final class XlaxLogo {
    public static final Identifier TEXTURE = Identifier.of("xlaxmenu", "textures/gui/logo.png");

    // ekranda kaplayacagi boyut (GUI birimi)
    public static final int W = 80;
    public static final int H = 42;

    // dosyanin gercek piksel boyutu (2x cozunurluk, net gorunsun diye)
    private static final int TEX_W = 160;
    private static final int TEX_H = 84;

    private XlaxLogo() {}

    public static void draw(DrawContext ctx, int x, int y) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0f, 0f, W, H, TEX_W, TEX_H, TEX_W, TEX_H);
    }
}
