package dev.skypicker;

/** On/off effects shown on the Extras tab. */
public enum Extra {
    SHOOTING_STARS("Shooting Stars"), FIREFLIES("Fireflies"), JUMP_RINGS("Jump Rings"),
    HALO("Halo"), WINGS("Wings"), CROWN("Crown"),
    PETALS("Cherry Petals"), SNOWFALL("Soft Snow"), EMBERS("Embers");

    public final String label;

    Extra(String label) {
        this.label = label;
    }

    boolean isWeather() {
        return this == PETALS || this == SNOWFALL || this == EMBERS;
    }
}
