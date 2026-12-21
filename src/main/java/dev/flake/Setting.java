package dev.flake;

public class Setting {
    public final String name;
    public double value;
    public final double min, max, step;
    public final boolean bool;

    Setting(String name, double def, double min, double max, double step, boolean bool) {
        this.name = name; this.value = def; this.min = min; this.max = max; this.step = step; this.bool = bool;
    }

    public boolean on() { return value >= 0.5; }
    public int i() { return (int) Math.round(value); }

    /** up = left click, !up = right click. Booleans just flip. */
    public void adjust(boolean up) {
        if (bool) { value = on() ? 0 : 1; return; }
        double v = value + (up ? step : -step);
        value = Math.max(min, Math.min(max, Math.round(v * 100) / 100.0));
    }

    public String display() {
        if (bool) return on() ? "ON" : "OFF";
        return step >= 1 ? String.valueOf(i()) : String.valueOf(value);
    }
}
