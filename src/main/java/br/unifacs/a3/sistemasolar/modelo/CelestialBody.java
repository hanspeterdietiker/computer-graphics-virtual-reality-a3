package br.unifacs.a3.sistemasolar.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class CelestialBody {

    static final double FULL_TURN_DEGREES = 360.0;
    static final double HOURS_PER_DAY = 24.0;

    private final String name;
    private final float radius;
    private final float orbitalDistance;
    private final double orbitalPeriodDays;
    private final double rotationPeriodHours;
    private final float axialTiltDegrees;
    private final String texture;
    private final Rgb fallbackColor;
    private final List<CelestialBody> satellites;
    private final PlanetaryRings rings;

    private CelestialBody(Builder builder) {
        this.name = builder.name;
        this.radius = builder.radius;
        this.orbitalDistance = builder.orbitalDistance;
        this.orbitalPeriodDays = builder.orbitalPeriodDays;
        this.rotationPeriodHours = builder.rotationPeriodHours;
        this.axialTiltDegrees = builder.axialTiltDegrees;
        this.texture = builder.texture;
        this.fallbackColor = builder.fallbackColor;
        this.satellites = List.copyOf(builder.satellites);
        this.rings = builder.rings;
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public double orbitalAngle(double days) {
        return turnsToDegrees(days, orbitalPeriodDays);
    }

    public double rotationAngle(double days) {
        return turnsToDegrees(days * HOURS_PER_DAY, rotationPeriodHours);
    }

    public String getName() {
        return name;
    }

    public float getRadius() {
        return radius;
    }

    public float getOrbitalDistance() {
        return orbitalDistance;
    }

    public double getOrbitalPeriodDays() {
        return orbitalPeriodDays;
    }

    public double getRotationPeriodHours() {
        return rotationPeriodHours;
    }

    public float getAxialTiltDegrees() {
        return axialTiltDegrees;
    }

    public String getTexture() {
        return texture;
    }

    public Rgb getFallbackColor() {
        return fallbackColor;
    }

    public List<CelestialBody> getSatellites() {
        return satellites;
    }

    public Optional<PlanetaryRings> getRings() {
        return Optional.ofNullable(rings);
    }

    @Override
    public String toString() {
        return "CelestialBody[" + name + "]";
    }

    private static double turnsToDegrees(double elapsed, double period) {
        if (period == 0.0) {
            return 0.0;
        }
        return normalizeDegrees(FULL_TURN_DEGREES * (elapsed / period));
    }

    static double normalizeDegrees(double degrees) {
        double normalized = degrees % FULL_TURN_DEGREES;
        if (normalized < 0.0) {
            normalized += FULL_TURN_DEGREES;
        }
        return normalized >= FULL_TURN_DEGREES ? 0.0 : normalized;
    }

    public static final class Builder {

        private final String name;
        private final List<CelestialBody> satellites = new ArrayList<>();
        private float radius = 1f;
        private float orbitalDistance;
        private double orbitalPeriodDays;
        private double rotationPeriodHours;
        private float axialTiltDegrees;
        private String texture = "";
        private Rgb fallbackColor = Rgb.WHITE;
        private PlanetaryRings rings;

        private Builder(String name) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("O corpo celeste precisa de um nome");
            }
            this.name = name;
        }

        public Builder radius(float radius) {
            if (!(radius > 0f && Float.isFinite(radius))) {
                throw new IllegalArgumentException("Raio deve ser positivo: " + radius);
            }
            this.radius = radius;
            return this;
        }

        public Builder orbitalDistance(float orbitalDistance) {
            if (!(orbitalDistance >= 0f && Float.isFinite(orbitalDistance))) {
                throw new IllegalArgumentException("Distância orbital não pode ser negativa: " + orbitalDistance);
            }
            this.orbitalDistance = orbitalDistance;
            return this;
        }

        public Builder orbitalPeriodDays(double orbitalPeriodDays) {
            this.orbitalPeriodDays = requireFinite("Período orbital", orbitalPeriodDays);
            return this;
        }

        public Builder rotationPeriodHours(double rotationPeriodHours) {
            this.rotationPeriodHours = requireFinite("Período de rotação", rotationPeriodHours);
            return this;
        }

        public Builder axialTiltDegrees(float axialTiltDegrees) {
            this.axialTiltDegrees = (float) requireFinite("Inclinação do eixo", axialTiltDegrees);
            return this;
        }

        public Builder texture(String texture) {
            this.texture = Objects.requireNonNull(texture, "texture");
            return this;
        }

        public Builder fallbackColor(Rgb fallbackColor) {
            this.fallbackColor = Objects.requireNonNull(fallbackColor, "fallbackColor");
            return this;
        }

        public Builder rings(PlanetaryRings rings) {
            this.rings = Objects.requireNonNull(rings, "rings");
            return this;
        }

        public Builder satellite(CelestialBody satellite) {
            satellites.add(Objects.requireNonNull(satellite, "satellite"));
            return this;
        }

        public CelestialBody build() {
            return new CelestialBody(this);
        }

        private static double requireFinite(String field, double value) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(field + " deve ser um número finito: " + value);
            }
            return value;
        }
    }
}
