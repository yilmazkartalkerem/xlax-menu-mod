package com.xlax.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.List;

public class XlaxInfoScreen extends Screen {
    private final Screen parent;
    private final List<String> lines;
    private ButtonWidget back;

    public XlaxInfoScreen(Screen parent, String title, List<String> lines) {
        super(Text.literal(title));
        this.parent = parent;
        this.lines = lines;
    }

    @Override
    protected void init() {
        back = ButtonWidget.builder(Text.literal("Geri"), b -> this.client.setScreen(parent))
                .dimensions(this.width / 2 - 50, this.height - 40, 100, 20).build();
        this.addDrawableChild(back);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 40, XlaxClient.GOLD);
        int y = 70;
        for (String line : lines) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(line), this.width / 2, y, 0xFFFFFFFF);
            y += 14;
        }
        XlaxClient.skin(ctx, back, mx, my);
    }
}
