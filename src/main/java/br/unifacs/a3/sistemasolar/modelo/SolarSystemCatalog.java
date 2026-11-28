package br.unifacs.a3.sistemasolar.modelo;

public final class SolarSystemCatalog {

    public static final String DATA_SOURCE =
            "NASA Planetary Fact Sheet (https://nssdc.gsfc.nasa.gov/planetary/factsheet/)";

    private SolarSystemCatalog() {
    }

    public static CelestialBody createSun() {
        return CelestialBody.builder("Sol")
                .radius(5.0f)
                .rotationPeriodHours(609.1)
                .axialTiltDegrees(7.25f)
                .texture("sol.jpg")
                .fallbackColor(new Rgb(1.00f, 0.80f, 0.20f))
                .satellite(createMercury())
                .satellite(createVenus())
                .satellite(createEarth())
                .satellite(createMars())
                .satellite(createJupiter())
                .satellite(createSaturn())
                .satellite(createUranus())
                .satellite(createNeptune())
                .build();
    }

    private static CelestialBody createMercury() {
        return CelestialBody.builder("Mercúrio")
                .radius(0.40f)
                .orbitalDistance(9f)
                .orbitalPeriodDays(87.97)
                .rotationPeriodHours(1407.6)
                .axialTiltDegrees(0.03f)
                .texture("mercurio.jpg")
                .fallbackColor(new Rgb(0.60f, 0.58f, 0.55f))
                .build();
    }

    private static CelestialBody createVenus() {
        return CelestialBody.builder("Vênus")
                .radius(0.90f)
                .orbitalDistance(13f)
                .orbitalPeriodDays(224.70)
                .rotationPeriodHours(-5832.5)
                .axialTiltDegrees(177.4f)
                .texture("venus.jpg")
                .fallbackColor(new Rgb(0.90f, 0.78f, 0.55f))
                .build();
    }

    private static CelestialBody createEarth() {
        return CelestialBody.builder("Terra")
                .radius(1.00f)
                .orbitalDistance(18f)
                .orbitalPeriodDays(365.26)
                .rotationPeriodHours(23.93)
                .axialTiltDegrees(23.44f)
                .texture("terra.jpg")
                .fallbackColor(new Rgb(0.20f, 0.45f, 0.90f))
                .satellite(createMoon())
                .build();
    }

    private static CelestialBody createMoon() {
        return CelestialBody.builder("Lua")
                .radius(0.27f)
                .orbitalDistance(2.0f)
                .orbitalPeriodDays(27.32)
                .rotationPeriodHours(655.7)
                .axialTiltDegrees(6.68f)
                .texture("lua.jpg")
                .fallbackColor(new Rgb(0.75f, 0.75f, 0.75f))
                .build();
    }

    private static CelestialBody createMars() {
        return CelestialBody.builder("Marte")
                .radius(0.60f)
                .orbitalDistance(23f)
                .orbitalPeriodDays(686.98)
                .rotationPeriodHours(24.62)
                .axialTiltDegrees(25.19f)
                .texture("marte.jpg")
                .fallbackColor(new Rgb(0.80f, 0.35f, 0.20f))
                .build();
    }

    private static CelestialBody createJupiter() {
        return CelestialBody.builder("Júpiter")
                .radius(2.80f)
                .orbitalDistance(34f)
                .orbitalPeriodDays(4332.59)
                .rotationPeriodHours(9.93)
                .axialTiltDegrees(3.13f)
                .texture("jupiter.jpg")
                .fallbackColor(new Rgb(0.85f, 0.70f, 0.55f))
                .build();
    }

    private static CelestialBody createSaturn() {
        return CelestialBody.builder("Saturno")
                .radius(2.40f)
                .orbitalDistance(46f)
                .orbitalPeriodDays(10759.22)
                .rotationPeriodHours(10.66)
                .axialTiltDegrees(26.73f)
                .texture("saturno.jpg")
                .fallbackColor(new Rgb(0.90f, 0.82f, 0.60f))
                .rings(new PlanetaryRings(1.2f, 2.3f, "saturno_anel.png"))
                .build();
    }

    private static CelestialBody createUranus() {
        return CelestialBody.builder("Urano")
                .radius(1.70f)
                .orbitalDistance(57f)
                .orbitalPeriodDays(30688.50)
                .rotationPeriodHours(-17.24)
                .axialTiltDegrees(97.77f)
                .texture("urano.jpg")
                .fallbackColor(new Rgb(0.60f, 0.85f, 0.90f))
                .build();
    }

    private static CelestialBody createNeptune() {
        return CelestialBody.builder("Netuno")
                .radius(1.60f)
                .orbitalDistance(67f)
                .orbitalPeriodDays(60182.00)
                .rotationPeriodHours(16.11)
                .axialTiltDegrees(28.32f)
                .texture("netuno.jpg")
                .fallbackColor(new Rgb(0.25f, 0.40f, 0.90f))
                .build();
    }
}
