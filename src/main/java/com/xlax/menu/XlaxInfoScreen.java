package com.xlax.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class XlaxInfoScreen extends Screen {

    public record Person(String name, String role, String tag, int color) {}

    private final Screen parent;
    private final String heading;
    private final String subtitle;
    private final List<Person> people;
    private final List<String> lines;
    private ButtonWidget back;
    private long openedAt;

    public static XlaxInfoScreen credits(Screen parent) {
        return new XlaxInfoScreen(parent, "YAPIMCILAR", "Xlax MC'yi hayata geçirenler",
                List.of(
                        new Person("Kertfless", "Kurucu & Geliştirici", "KURUCU", XlaxClient.ORANGE),
                        new Person("Bibaskanapolion", "Geliştirici", "GELİŞTİRİCİ", XlaxClient.HOV_EDGE)),
                List.of());
    }

    public static XlaxInfoScreen message(Screen parent, String heading, String subtitle, String line) {
        return new XlaxInfoScreen(parent, heading, subtitle, List.of(), List.of(line));
    }

    private XlaxInfoScreen(Screen parent, String heading, String subtitle, List<Person> people, List<String> lines) {
        super(Text.literal(heading));
        this.parent = parent;
        this.heading = heading;
        this.subtitle = subtitle;
        this.people = people;
        this.lines = lines;
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        back = ButtonWidget.builder(Text.literal("Geri"), b -> this.close())
                .dimensions(this.width / 2 - 60, this.height - 34, 120, 20).build();
        this.addDrawableChild(back);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    private static int alpha(int argb, double f) {
        int a = (int) ((argb >>> 24) * Math.max(0, Math.min(1, f)));
        return (a << 24) | (argb & 0xFFFFFF);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        long t = System.currentTimeMillis();

        ctx.fillGradient(0, 0, this.width, this.height, 0xFA140E09, 0xFA261A11);

        int barH = 3;
        ctx.fill(0, 0, this.width, barH, XlaxClient.ORANGE);
        ctx.fill(0, this.height - barH, this.width, this.height, XlaxClient.ORANGE);
        int span = this.width + 120;
        int p1 = (int) ((t / 9) % span) - 60;
        int p2 = this.width - ((int) ((t / 9) % span) - 60);
        ctx.fill(Math.max(0, p1), 0, Math.min(this.width, p1 + 60), barH, 0xCCFFE3B0);
        ctx.fill(Math.max(0, p2 - 60), this.height - barH, Math.min(this.width, p2), this.height, 0xCCFFE3B0);

        int cardW = Math.min(250, this.width - 40);
        int cardH = 34, gap = 8;
        int contentH = 34 + 16 + people.size() * (cardH + gap) + lines.size() * 14;
        int y = Math.max(14, (this.height - contentH) / 2 - 8);

        StringBuilder spaced = new StringBuilder();
        for (int i = 0; i < heading.length(); i++) {
            spaced.append(heading.charAt(i));
            if (i < heading.length() - 1) spaced.append(' ');
        }
        Text title = Text.literal(spaced.toString()).formatted(Formatting.BOLD);
        ctx.drawTextWithShadow(tr, title, this.width / 2 - tr.getWidth(title) / 2, y, XlaxClient.ORANGE);
        int ulW = 28;
        ctx.fill(this.width / 2 - ulW / 2, y + 14, this.width / 2 + ulW / 2, y + 16, XlaxClient.HOV_EDGE);
        ctx.drawTextWithShadow(tr, Text.literal(subtitle),
                this.width / 2 - tr.getWidth(subtitle) / 2, y + 22, XlaxClient.MUTED);
        y += 48;

        for (int i = 0; i < people.size(); i++) {
            Person pr = people.get(i);
            double prog = Math.max(0, Math.min(1, (t - openedAt - 120 - i * 110L) / 300.0));
            double e = 1 - Math.pow(1 - prog, 3);
            int offX = (int) ((1 - e) * 36);
            int cx = (this.width -
