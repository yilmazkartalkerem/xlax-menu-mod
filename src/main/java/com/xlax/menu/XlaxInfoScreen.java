package com.xlax.menu;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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

    private int boxW() { return 240; }
    private int boxH() { return 80 + lines.size() * 14 + 30; }

    @Override
    protected void init() {
        int bx = (this.width - boxW()) / 2;
        int by = (this.height - boxH()) / 2;
        back = ButtonWidget.builder(Text.literal("Geri"), b -> this.client.setScreen(parent))
                .dimensions(bx + 20, by + boxH() - 34, boxW() - 40, 20).build();
        this.addDrawableChild(back);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int bx = (this.width - boxW()) / 2;
        int by = (this.height - boxH()) / 2;
        ctx.fill(bx, by, bx + boxW(), by + boxH(), XlaxClient.EDGE);
        ctx.fill(bx + 1, by + 1, bx + boxW() - 1, by + boxH() - 1, XlaxClient.BG);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                this.title.copy().formatted(Formatting.BOLD), this.width / 2, by + 16, XlaxClient.GOLD);
        ctx.fill(bx + 20, by + 34, bx + boxW() - 20, by + 35, XlaxClient.EDGE);
        int y = by + 50;
        for (String line : lines) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal(line), this.width / 2, y, XlaxClient.TEXT);
            y += 14;
        }
        XlaxClient.skin(ctx, back, mx, my, XlaxClient.Look.NORMAL);
    }
}
