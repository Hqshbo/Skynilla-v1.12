package com.example.hyperion;

/** Name colors. DIVINE pulses through the rainbow. */
public enum Tier {
    COMMON(0xAAAAAA), RARE(0x5555FF), EPIC(0xAA00AA), LEGENDARY(0xFFAA00), MYTHIC(0xFF55FF), DIVINE(-1);

    private final int color;

    Tier(int color) { this.color = color; }

    public int color() {
        if (color >= 0) return color;
        float hue = (System.currentTimeMillis() % 3000L) / 3000f;
        return java.awt.Color.HSBtoRGB(hue, 0.65f, 1.0f) & 0xFFFFFF;
    }
}
