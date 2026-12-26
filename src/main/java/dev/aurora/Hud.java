package dev.aurora;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class Hud {
    private static final int BG = 0xB0101018;
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        if (Config.on(Module.WATERMARK)) {
            int ping = 0;
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(player.getUuid());
                if (entry != null) ping = entry.getLatency();
            }
            panel(ctx, 5, 5, "Aurora  |  " + mc.getCurrentFps() + " FPS  |  " + ping + " ms");
        }

        if (Config.on(Module.COORDS)) {
            panel(ctx, 5, h - 20, String.format("XYZ  %d  %d  %d",
                    player.getBlockX(), player.getBlockY(), player.getBlockZ()));
        }

        if (Config.on(Module.KEYSTROKES)) {
            key(ctx, mc.options.forwardKey, "W", 27, 24, 20);
            key(ctx, mc.options.leftKey, "A", 5, 46, 20);
            key(ctx, mc.options.backKey, "S", 27, 46, 20);
            key(ctx, mc.options.rightKey, "D", 49, 46, 20);
            key(ctx, mc.options.jumpKey, "___", 5, 68, 64);
        }

        if (Config.on(Module.ARMOR)) {
            int x = w / 2 + 100;
            for (EquipmentSlot slot : ARMOR) {
                ItemStack stack = player.getEquippedStack(slot);
                if (stack.isEmpty()) continue;
                ctx.drawItem(stack, x, h - 20);
                ctx.drawStackOverlay(mc.textRenderer, stack, x, h - 20);
                x += 18;
            }
        }

        if (Config.on(Module.POTIONS)) {
            int y = h / 2 - 40;
            for (StatusEffectInstance effect : player.getStatusEffects()) {
                String name = effect.getEffectType().value().getName().getString();
                int seconds = effect.getDuration() / 20;
                String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
                panel(ctx, 5, y, name + " " + (effect.getAmplifier() + 1) + "  " + time);
                y += 17;
            }
        }

        if (Config.on(Module.TOTEMS)) {
            int count = 0;
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
            }
            if (count > 0) {
                ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), w / 2 - 118, h - 20);
                ctx.drawTextWithShadow(mc.textRenderer, "x" + count, w / 2 - 132, h - 15, 0xFFFFFFFF);
            }
        }

        LivingEntity target = Effects.target;
        if (Config.on(Module.TARGET_HUD) && target != null) {
            int x = w / 2 + 20;
            int y = h / 2 + 20;
            ctx.fill(x, y, x + 120, y + 34, BG);
            ctx.drawTextWithShadow(mc.textRenderer, target.getName(), x + 6, y + 5, 0xFFFFFFFF);
            String hp = String.format("%.1f HP", target.getHealth() + target.getAbsorptionAmount());
            ctx.drawTextWithShadow(mc.textRenderer, hp, x + 6, y + 16, 0xFFBBBBCC);
            float part = Math.max(0, Math.min(1, target.getHealth() / target.getMaxHealth()));
            ctx.fill(x + 6, y + 28, x + 114, y + 30, 0xFF2A2A36);
            gradient(ctx, x + 6, y + 28, (int) (108 * part), 2);
        }

        int cx = w / 2;
        int cy = h / 2;
        if (Config.on(Module.CROSSHAIR) && mc.options.getPerspective().isFirstPerson()) {
            int gap = 2 + (int) ((1 - player.getAttackCooldownProgress(0)) * 5);
            int color = 0xFF000000 | Config.color(0);
            ctx.fill(cx - gap - 4, cy, cx - gap, cy + 1, color);
            ctx.fill(cx + gap + 1, cy, cx + gap + 5, cy + 1, color);
            ctx.fill(cx, cy - gap - 4, cx + 1, cy - gap, color);
            ctx.fill(cx, cy + gap + 1, cx + 1, cy + gap + 5, color);
        }

        if (Config.on(Module.HIT_MARKER) && Effects.hitTicks > 0) {
            int color = 0xFF000000 | Config.color(1);
            for (int i = 5; i < 9; i++) {
                ctx.fill(cx - i, cy - i, cx - i + 1, cy - i + 1, color);
                ctx.fill(cx + i, cy - i, cx + i + 1, cy - i + 1, color);
                ctx.fill(cx - i, cy + i, cx - i + 1, cy + i + 1, color);
                ctx.fill(cx + i, cy + i, cx + i + 1, cy + i + 1, color);
            }
        }
    }

    private static void panel(DrawContext ctx, int x, int y, String text) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int width = mc.textRenderer.getWidth(text) + 12;
        ctx.fill(x, y, x + width, y + 15, BG);
        gradient(ctx, x, y, width, 1);
        ctx.drawTextWithShadow(mc.textRenderer, text, x + 6, y + 4, 0xFFFFFFFF);
    }

    private static void key(DrawContext ctx, KeyBinding key, String label, int x, int y, int width) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ctx.fill(x, y, x + width, y + 20, key.isPressed() ? 0xD0000000 | Config.color(0) : BG);
        int textX = x + (width - mc.textRenderer.getWidth(label)) / 2;
        ctx.drawTextWithShadow(mc.textRenderer, label, textX, y + 6, 0xFFFFFFFF);
    }

    static void gradient(DrawContext ctx, int x, int y, int width, int height) {
        for (int i = 0; i < width; i++) {
            ctx.fill(x + i, y, x + i + 1, y + height, 0xFF000000 | Config.color(i / (float) width));
        }
    }
}
