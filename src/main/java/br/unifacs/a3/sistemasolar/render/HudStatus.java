package br.unifacs.a3.sistemasolar.render;

import java.util.List;
import java.util.Locale;

public record HudStatus(double framesPerSecond, double days, double daysPerSecond, boolean paused, String focus) {

    static final double DAYS_PER_YEAR = 365.25;
    static final String FREE_CAMERA = "livre";
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public List<String> lines() {
        return List.of(
                format("FPS: %.0f", framesPerSecond),
                format("Tempo: %.1f dias (%.2f anos)", days, days / DAYS_PER_YEAR),
                format("Velocidade: %s dias/s%s", formatSpeed(), paused ? " (pausado)" : ""),
                "Foco: " + focus);
    }

    private String formatSpeed() {
        return daysPerSecond >= 1.0 ? format("%.0f", daysPerSecond) : format("%.3f", daysPerSecond);
    }

    private static String format(String pattern, Object... values) {
        return String.format(PT_BR, pattern, values);
    }
}
