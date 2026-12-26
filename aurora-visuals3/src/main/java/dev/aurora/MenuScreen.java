package dev.aurora;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int W = 160;
    private static final int H = 18;
    private static final int GAP = 4;

    public MenuScreen() {
        super(Text.literal("Aurora Visuals"));
    }

    private int buttonX(int i) {
        return width / 2 - W - GAP / 2 + (i % 2) * (W + GAP);
    }

    private int buttonY(int i) {
        return 40 + (i / 2) * (H + GAP);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Aurora Visuals", width / 2, 18, 0xFF000000 | Config.color(0));
        Hud.gradient(ctx, width / 2 - 60, 30, 120, 2);

        Module[] modules = Module.values();
        for (int i = 0; i < modules.length; i++) {
            button(ctx, i, modules[i].title, Config.on(modules[i]), mouseX, mouseY);
        }
        int n = modules.length;
        button(ctx, n, "Тема: " + Config.THEME_NAMES[Math.floorMod(Config.data.theme, 4)], false, mouseX, mouseY);
        button(ctx, n + 1, "Время: " + Config.TIME_NAMES[Math.floorMod(Config.data.time, 5)], false, mouseX, mouseY);
    }

    private void button(DrawContext ctx, int i, String label, boolean enabled, int mouseX, int mouseY) {
        int x = buttonX(i);
        int y = buttonY(i);
        ctx.fill(x, y, x + W, y + H, inside(i, mouseX, mouseY) ? 0xE02A2A3A : 0xD0141420);
        if (enabled) ctx.fill(x, y, x + 3, y + H, 0xFF000000 | Config.color(0));
        ctx.drawTextWithShadow(textRenderer, label, x + 9, y + 5, enabled ? 0xFFFFFFFF : 0xFFAAAABB);
    }

    private boolean inside(int i, double mouseX, double mouseY) {
        int x = buttonX(i);
        int y = buttonY(i);
        return mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + H;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        Module[] modules = Module.values();
        for (int i = 0; i < modules.length; i++) {
            if (inside(i, mouseX, mouseY)) {
                Config.toggle(modules[i]);
                return true;
            }
        }
        if (inside(modules.length, mouseX, mouseY)) {
            Config.data.theme = (Config.data.theme + 1) % Config.THEME_NAMES.length;
            Config.save();
            return true;
        }
        if (inside(modules.length + 1, mouseX, mouseY)) {
            Config.data.time = (Config.data.time + 1) % Config.TIME_NAMES.length;
            Config.save();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
