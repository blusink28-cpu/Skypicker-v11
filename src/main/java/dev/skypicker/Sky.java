package dev.skypicker;

/** Add a line here to add a new sky: name, sky color, horizon color, star brightness (0-1). */
public enum Sky {
    VANILLA("Vanilla", 0x78A7FF, 0xC0D8FF, 0f),
    ORANGE("Orange Sunset", 0x8A3B5C, 0xFF9A2E, 0.15f),
    PURPLE("Purple Night", 0x1D0A45, 0x8E45D6, 1f),
    GREEN("Green Starry", 0x031F17, 0x23B872, 1f),
    BLOOD("Blood Moon", 0x1C0206, 0xA11D2B, 0.6f),
    OCEAN("Ocean Blue", 0x0B2A6F, 0x4FB8FF, 0.3f),
    PINK("Cotton Candy", 0x7FA8FF, 0xFF9ED8, 0f),
    GALAXY("Deep Galaxy", 0x02020E, 0x1B1446, 1f),
    SYNTH("Synthwave", 0x24085C, 0xFF3FA4, 0.7f),
    ICE("Frozen Teal", 0x0F4C5C, 0x9FF5F0, 0.4f),
    GOLD("Golden Hour", 0x5C7FC4, 0xFFD36B, 0f),
    MIDNIGHT("Midnight Blue", 0x040B24, 0x1F4591, 0.9f),
    LAVENDER("Lavender Dawn", 0x6C63B5, 0xF2B8E6, 0.25f),
    NORTHERN("Northern Lights", 0x030A1C, 0x0E3B4A, 1f),
    EMERALD("Emerald Dream", 0x02261C, 0x0F6B55, 0.9f),
    CRIMSON("Crimson Aurora", 0x12020A, 0x4A0E2A, 1f),
    ARCTIC("Arctic Night", 0x061426, 0x2C6E8F, 1f),
    NEBULA("Nebula", 0x0C0320, 0x3A1466, 1f),
    PEACH("Peach Dawn", 0x86A8E0, 0xFFC1A1, 0f),
    LIME("Toxic Lime", 0x0B1A04, 0x7BD12A, 0.4f),
    ROYAL("Royal Blue", 0x0A1670, 0x3D5CFF, 0.6f),
    ROSE("Rose Dusk", 0x3B1C4A, 0xE0708C, 0.5f);

    public final String label;
    public final int top, horizon;
    public final float stars;
    /** Northern lights colors; 0 means this sky has none. */
    public int aurora, auroraTop;

    static {
        NORTHERN.lights(0x2BFF9A, 0x8A5CFF);
        GREEN.lights(0x3CFF8F, 0x1FD6C0);
        PURPLE.lights(0xC05CFF, 0xFF5CD0);
        GALAXY.lights(0x5C6BFF, 0xB05CFF);
        ICE.lights(0x6CFFF0, 0x6CA8FF);
        EMERALD.lights(0x20E890, 0xB6FF6C);
        CRIMSON.lights(0xFF3355, 0xB040FF);
        ARCTIC.lights(0x7FFFD4, 0x4FA8FF);
        NEBULA.lights(0xFF4FD8, 0x4FD8FF);
    }

    private void lights(int main, int upper) {
        aurora = main;
        auroraTop = upper;
    }

    Sky(String label, int top, int horizon, float stars) {
        this.label = label;
        this.top = 0xFF000000 | top;
        this.horizon = 0xFF000000 | horizon;
        this.stars = stars;
    }
}
