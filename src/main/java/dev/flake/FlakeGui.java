package dev.flake;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FlakeGui extends Screen {
    static final int W = 300, RH = 26, SH = 18, HEAD = 34, SPROW = 22;
    FModule open;

    interface Visitor { void sp(int y); void mod(FModule m, int y); void set(Setting s, int y); }

    public FlakeGui() { super(Text.literal("FLAKE CLIENT")); }

    int x0() { return (width - W) / 2; }

    void layout(Visitor v) {
        int y = 24 + HEAD;
        v.sp(y); y += SPROW + 4;
        for (FModule m : FlakeClient.MODULES) {
            v.mod(m, y); y += RH;
            if (m == open) for (Setting s : m.settings) { v.set(s, y); y += SH; }
            y += 3;
        }
    }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        int x = x0();
        g.fill(0, 0, width, height, 0x90000000);
        g.fill(x, 24, x + W, 24 + HEAD, 0xF00E1420);
        g.fill(x, 24 + HEAD - 2, x + W, 24 + HEAD, 0xFF4FC3F7);
        g.drawText(textRenderer, "FLAKE CLIENT", x + 10, 33, 0xFF4FC3F7, true);
        g.drawText(textRenderer, "Right Shift = close", x + W - 10 - textRenderer.getWidth("Right Shift = close"), 33, 0xFF8899AA, false);

        layout(new Visitor() {
            public void sp(int y) {
                g.fill(x, y, x + W, y + SPROW, 0xE0182030);
                String st = Config.singleplayerOnly
                    ? (client.isInSingleplayer() ? "Singleplayer: modules active" : "Multiplayer: modules blocked")
                    : "Multiplayer allowed (you are responsible for server rules)";
                g.drawText(textRenderer, "Singleplayer only: " + (Config.singleplayerOnly ? "ON" : "OFF"), x + 10, y + 3, 0xFFFFFFFF, true);
                g.drawText(textRenderer, st, x + 10, y + 12, Config.singleplayerOnly && !client.isInSingleplayer() ? 0xFFFF8A65 : 0xFF81C784, false);
            }
            public void mod(FModule m, int y) {
                boolean hov = mx >= x && mx < x + W && my >= y && my < y + RH;
                g.fill(x, y, x + W, y + RH, hov ? 0xF0223048 : 0xE0182030);
                g.fill(x, y, x + 3, y + RH, m.enabled ? 0xFF4CAF50 : 0xFF555F6E);
                g.drawText(textRenderer, m.name, x + 10, y + 4, 0xFFFFFFFF, true);
                g.drawText(textRenderer, m.desc, x + 10, y + 15, 0xFF8899AA, false);
                int pw = 36, px = x + W - pw - 8;
                g.fill(px, y + 5, px + pw, y + RH - 5, m.enabled ? 0xFF2E7D32 : 0xFF8E2A2A);
                String t = m.enabled ? "ON" : "OFF";
                g.drawText(textRenderer, t, px + (pw - textRenderer.getWidth(t)) / 2, y + 9, 0xFFFFFFFF, true);
            }
            public void set(Setting s, int y) {
                g.fill(x + 6, y, x + W, y + SH, 0xD0121824);
                g.drawText(textRenderer, s.name, x + 14, y + 5, 0xFFB0BEC5, false);
                String v = s.display();
                g.drawText(textRenderer, v, x + W - 10 - textRenderer.getWidth(v), y + 5,
                    s.bool ? (s.on() ? 0xFF81C784 : 0xFFE57373) : 0xFF4FC3F7, false);
            }
        });
        g.drawText(textRenderer, "Left click: toggle / +   Right click: settings / -", x, height - 14, 0xFF667788, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y(); int btn = click.button(); int x = x0();
        boolean[] hit = {false};
        layout(new Visitor() {
            public void sp(int y) {
                if (mx >= x && mx < x + W && my >= y && my < y + SPROW) { Config.singleplayerOnly = !Config.singleplayerOnly; hit[0] = true; }
            }
            public void mod(FModule m, int y) {
                if (mx >= x && mx < x + W && my >= y && my < y + RH) {
                    if (btn == 0) m.toggle();
                    else if (btn == 1) open = (open == m) ? null : m;
                    hit[0] = true;
                }
            }
            public void set(Setting s, int y) {
                if (mx >= x && mx < x + W && my >= y && my < y + SH) {
                    if (btn == 0) s.adjust(true); else if (btn == 1) s.adjust(false);
                    hit[0] = true;
                }
            }
        });
        if (hit[0]) { Config.save(); return true; }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { Config.save(); }
}
