package dev.skypicker;

public enum AuraColor {
    MATCH("Match Sky", 0),
    ICE("Ice Blue", 0x4FB8FF), CYAN("Cyan", 0x2FF5FF), PURPLE("Purple", 0xA64DFF),
    PINK("Pink", 0xFF5CC8), RED("Red", 0xFF3344), ORANGE("Orange", 0xFF8C2E),
    GOLD("Gold", 0xFFD447), LIME("Lime", 0x9BFF3C), GREEN("Green", 0x2BFF9A),
    WHITE("White", 0xE8F4FF);

    public final String label;
    private final int rgb;

    AuraColor(String label, int rgb) {
        this.label = label;
        this.rgb = rgb;
    }

    /** The color to draw with; "Match Sky" follows the sky. */
    public int color(Sky sky) {
        if (rgb != 0) return rgb;
        if (sky.aurora != 0) return sky.aurora;
        return sky.horizon & 0xFFFFFF;
    }
}
