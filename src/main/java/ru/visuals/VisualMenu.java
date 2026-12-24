package ru.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class VisualMenu extends Screen {
    private static final String[] TABS = {"Визуалы", "Рука", "HUD"};
    private static final int W = 320, H = 190, ACCENT = 0xFF8B5CF6;
    private static String tab = TABS[0];

    public VisualMenu() {
        super(Component.literal("OpralVisuals"));
    }

    private int left() { return width / 2 - W / 2; }
    private int top() { return height / 2 - H / 2; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = left(), y = top();
        g.fill(x, y, x + W, y + H, 0xF0121018);
        g.fill(x, y, x + W, y + 2, ACCENT);
        g.fill(x, y + 2, x + 80, y + H, 0xFF1A1724);
        g.drawString(font, "OPRAL VISUALS", x + 90, y + 12, ACCENT);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 32 + i * 24;
            boolean active = TABS[i].equals(tab);
            if (active || inside(mx, my, x + 6, ty, 68, 20))
                g.fill(x + 6, ty, x + 74, ty + 20, active ? ACCENT : 0x30FFFFFF);
            g.drawString(font, TABS[i], x + 14, ty + 6, 0xFFFFFFFF);
        }

        int row = y + 30;
        for (Settings.Option o : Settings.ALL) {
            if (!o.tab.equals(tab)) continue;
            g.fill(x + 90, row, x + W - 10, row + 24, inside(mx, my, x + 90, row, W - 100, 24) ? 0xFF2A2540 : 0xFF1F1B2D);
            g.drawString(font, o.name, x + 98, row + 8, 0xFFFFFFFF);
            if (o.isToggle()) {
                int sx = x + W - 44;
                g.fill(sx, row + 6, sx + 26, row + 18, o.on() ? ACCENT : 0xFF4B4759);
                int knob = sx + (o.on() ? 16 : 2);
                g.fill(knob, row + 8, knob + 8, row + 16, 0xFFFFFFFF);
            } else {
                g.drawString(font, "<", x + W - 76, row + 8, ACCENT);
                g.drawCenteredString(font, o.text(), x + W - 48, row + 8, 0xFFFFFFFF);
                g.drawString(font, ">", x + W - 24, row + 8, ACCENT);
            }
            row += 28;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = left(), y = top();
        for (int i = 0; i < TABS.length; i++) {
            if (!inside(mx, my, x + 6, y + 32 + i * 24, 68, 20)) continue;
            tab = TABS[i];
            return true;
        }
        int row = y + 30;
        for (Settings.Option o : Settings.ALL) {
            if (!o.tab.equals(tab)) continue;
            if (inside(mx, my, x + 90, row, W - 100, 24)) {
                if (o.isToggle()) o.change(0);
                else if (mx >= x + W - 84) o.change(mx < x + W - 48 ? -1 : 1);
                return true;
            }
            row += 28;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (VisualsClient.openKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
