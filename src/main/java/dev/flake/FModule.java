package dev.flake;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public abstract class FModule {
    public final String name, desc;
    public boolean enabled = false; // every module starts OFF
    public final List<Setting> settings = new ArrayList<>();
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    protected FModule(String name, String desc) { this.name = name; this.desc = desc; }

    protected Setting num(String n, double def, double min, double max, double step) {
        Setting s = new Setting(n, def, min, max, step, false); settings.add(s); return s;
    }
    protected Setting bool(String n, boolean def) {
        Setting s = new Setting(n, def ? 1 : 0, 0, 1, 1, true); settings.add(s); return s;
    }

    public void toggle() { enabled = !enabled; if (enabled) onEnable(); else onDisable(); }
    public void onEnable() {}
    public void onDisable() {}
    public abstract void tick();
}
