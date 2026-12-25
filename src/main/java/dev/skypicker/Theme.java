package dev.skypicker;

/** One click sets sky, aura, trail and falling effect together. */
public enum Theme {
    FROZEN("Theme: Frozen", Sky.ICE, AuraColor.ICE, Trail.SNOW, Extra.SNOWFALL),
    BLOOD("Theme: Blood", Sky.BLOOD, AuraColor.RED, Trail.FIRE, Extra.EMBERS),
    CHERRY("Theme: Cherry", Sky.PINK, AuraColor.PINK, Trail.HEARTS, Extra.PETALS),
    NORTH("Theme: North", Sky.NORTHERN, AuraColor.GREEN, Trail.STARS, null),
    SYNTH("Theme: Synth", Sky.SYNTH, AuraColor.PINK, Trail.RAINBOW, null);

    public final String label;
    final Sky sky;
    private final AuraColor aura;
    final Trail trail;
    private final Extra weather;

    Theme(String label, Sky sky, AuraColor aura, Trail trail, Extra weather) {
        this.label = label;
        this.sky = sky;
        this.aura = aura;
        this.trail = trail;
        this.weather = weather;
    }

    void apply() {
        SkyPicker.current = sky;
        SkyPicker.aura = aura;
        SkyPicker.trail = trail;
        SkyPicker.extras.removeIf(Extra::isWeather);
        if (weather != null) SkyPicker.extras.add(weather);
        SkyPicker.save();
    }
}
