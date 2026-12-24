package ru.visuals;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class Visuals {
    private static final int[] COLORS = {0x8B5CF6, 0xFF3355, 0x33E0FF, 0x55FF66, 0xFFD23F};
    private static LivingEntity target;
    private static int timer, age;

    public static void setTarget(LivingEntity entity) {
        target = entity;
        timer = 100;
    }

    /** Цель показывается, только если вы её реально видите: сквозь стены ничего не подсвечивается. */
    private static boolean visible(Minecraft mc) {
        return target != null && timer > 0 && mc.player != null && target.isAlive()
                && target.level() == mc.level && !target.isInvisible() && mc.player.hasLineOfSight(target);
    }

    public static void tick(Minecraft mc) {
        if (mc.isPaused()) return;
        age++;
        if (timer > 0) timer--;
        if (!Settings.TARGET.on() || !visible(mc)) return;
        DustParticleOptions dust = new DustParticleOptions(COLORS[(int) Settings.TARGET_COLOR.value - 1], 0.7f);
        double r = Settings.TARGET_SIZE.value;
        double h = (Math.sin(age * 0.15) + 1) / 2 * target.getBbHeight();
        for (int i = 0; i < 6; i++) {
            double a = age * 0.25 + i * Math.PI / 12;
            for (int side = 0; side < 2; side++) {
                double angle = a + side * Math.PI;
                mc.level.addParticle(dust, target.getX() + Math.cos(angle) * r, target.getY() + h,
                        target.getZ() + Math.sin(angle) * r, 0, 0, 0);
            }
        }
    }

    public static void renderHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        int w = g.guiWidth(), h = g.guiHeight();

        if (Settings.INFO.on()) {
            var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
            var pos = mc.player.blockPosition();
            line(g, mc, "FPS " + mc.getFps() + "  |  " + (info == null ? 0 : info.getLatency()) + " ms", 4);
            line(g, mc, "XYZ " + pos.getX() + " " + pos.getY() + " " + pos.getZ(), 18);
        }
        if (Settings.KEYS.on()) {
            var o = mc.options;
            key(g, mc, o.keyUp, "W", 28, 36, 20);
            key(g, mc, o.keyLeft, "A", 6, 58, 20);
            key(g, mc, o.keyDown, "S", 28, 58, 20);
            key(g, mc, o.keyRight, "D", 50, 58, 20);
            key(g, mc, o.keyAttack, "LMB", 6, 80, 31);
            key(g, mc, o.keyUse, "RMB", 39, 80, 31);
        }
        if (Settings.ARMOR.on()) {
            int x = w / 2 + 95;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (stack.isEmpty()) continue;
                g.renderItem(stack, x, h - 20);
                g.renderItemDecorations(mc.font, stack, x, h - 20);
                x += 18;
            }
        }
        if (Settings.TARGET_HUD.on() && visible(mc)) {
            int x = w / 2 + 14, y = h / 2 + 14;
            float hp = Math.max(0, Math.min(1, target.getHealth() / target.getMaxHealth()));
            g.fill(x, y, x + 120, y + 32, 0xC0121018);
            g.drawString(mc.font, target.getName().getString(), x + 6, y + 5, 0xFFFFFFFF);
            g.drawString(mc.font, (int) Math.ceil(target.getHealth()) + " HP", x + 6, y + 16, 0xFFBBBBCC);
            g.fill(x + 6, y + 26, x + 114, y + 29, 0xFF33303F);
            g.fill(x + 6, y + 26, x + 6 + (int) (108 * hp), y + 29,
                    0xFF000000 | COLORS[(int) Settings.TARGET_COLOR.value - 1]);
        }
    }

    private static void line(GuiGraphics g, Minecraft mc, String text, int y) {
        g.fill(4, y, 12 + mc.font.width(text), y + 13, 0xA0121018);
        g.drawString(mc.font, text, 8, y + 3, 0xFFFFFFFF);
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping key, String label, int x, int y, int width) {
        g.fill(x, y, x + width, y + 20, key.isDown() ? 0xD08B5CF6 : 0xA0121018);
        g.drawCenteredString(mc.font, label, x + width / 2, y + 6, 0xFFFFFFFF);
    }
}
