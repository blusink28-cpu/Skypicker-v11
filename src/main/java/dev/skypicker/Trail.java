package dev.skypicker;

public enum Trail {
    OFF("No Trail"), STARS("Stars"), HEARTS("Hearts"), SPARKLES("Sparkles"), SNOW("Snow"),
    BUBBLES("Bubbles"), DIAMONDS("Diamonds"), RINGS("Rings"), FIRE("Fire"), COMET("Comet"),
    RIBBON("Ribbon"), RAINBOW("Rainbow"), HELIX("Double Helix");

    public final String label;

    Trail(String label) {
        this.label = label;
    }
}
