package br.unifacs.a3.sistemasolar.modelo;

public record Rgb(float red, float green, float blue) {

    public static final Rgb WHITE = new Rgb(1f, 1f, 1f);

    public Rgb {
        requireUnitInterval("red", red);
        requireUnitInterval("green", green);
        requireUnitInterval("blue", blue);
    }

    private static void requireUnitInterval(String channel, float value) {
        if (!(value >= 0f && value <= 1f)) {
            throw new IllegalArgumentException("Canal " + channel + " deve estar em [0, 1]: " + value);
        }
    }
}
