package br.unifacs.a3.sistemasolar.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CelestialBodyTest {

    private static final double TOLERANCE = 1e-9;

    private static final CelestialBody EARTH = CelestialBody.builder("Terra")
            .orbitalPeriodDays(365.26)
            .rotationPeriodHours(23.93)
            .build();

    private static final CelestialBody VENUS = CelestialBody.builder("Vênus")
            .orbitalPeriodDays(224.70)
            .rotationPeriodHours(-5832.5)
            .build();

    @Test
    void earthAfterQuarterYearIsAtNinetyDegrees() {
        assertEquals(90.0, EARTH.orbitalAngle(365.26 / 4), TOLERANCE);
    }

    @Test
    void orbitalAngleWrapsAfterFullPeriod() {
        assertEquals(0.0, EARTH.orbitalAngle(365.26), TOLERANCE);
        assertEquals(90.0, EARTH.orbitalAngle(365.26 * 3 + 365.26 / 4), 1e-6);
    }

    @Test
    void rotationAngleConvertsDaysToHours() {
        assertEquals(180.0, EARTH.rotationAngle(23.93 / 24 / 2), TOLERANCE);
    }

    @Test
    void venusRotatesInNegativeDirection() {
        double stepAfterOneDay = 360.0 * 24.0 / 5832.5;
        assertEquals(360.0 - stepAfterOneDay, VENUS.rotationAngle(1.0), TOLERANCE);
    }

    @Test
    void negativeOrbitalPeriodReversesDirection() {
        CelestialBody retrograde = CelestialBody.builder("Retrógrado").orbitalPeriodDays(-100).build();
        assertEquals(270.0, retrograde.orbitalAngle(25), TOLERANCE);
    }

    @Test
    void zeroOrbitalPeriodKeepsBodyStill() {
        CelestialBody sun = CelestialBody.builder("Sol").rotationPeriodHours(609.1).build();
        assertEquals(0.0, sun.orbitalAngle(0), TOLERANCE);
        assertEquals(0.0, sun.orbitalAngle(12345.6), TOLERANCE);
    }

    @Test
    void zeroRotationPeriodKeepsBodyStill() {
        assertEquals(0.0, CelestialBody.builder("Fixo").build().rotationAngle(42), TOLERANCE);
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1e6, -365.26, -0.001, 0, 0.001, 91.315, 365.26, 1e6, 1e12})
    void anglesAreAlwaysInHalfOpenTurnRange(double days) {
        for (CelestialBody body : List.of(EARTH, VENUS)) {
            assertInTurnRange(body.orbitalAngle(days));
            assertInTurnRange(body.rotationAngle(days));
        }
    }

    @Test
    void normalizationNeverReturnsFullTurn() {
        assertEquals(0.0, CelestialBody.normalizeDegrees(-1e-15), TOLERANCE);
        assertEquals(0.0, CelestialBody.normalizeDegrees(720.0), TOLERANCE);
        assertEquals(350.0, CelestialBody.normalizeDegrees(-10.0), TOLERANCE);
    }

    @Test
    void builderKeepsAllProperties() {
        Rgb blue = new Rgb(0.2f, 0.4f, 1f);
        CelestialBody body = CelestialBody.builder("Terra")
                .radius(1f)
                .orbitalDistance(18f)
                .orbitalPeriodDays(365.26)
                .rotationPeriodHours(23.93)
                .axialTiltDegrees(23.44f)
                .texture("terra.jpg")
                .fallbackColor(blue)
                .build();

        assertEquals("Terra", body.getName());
        assertEquals(1f, body.getRadius());
        assertEquals(18f, body.getOrbitalDistance());
        assertEquals(365.26, body.getOrbitalPeriodDays());
        assertEquals(23.93, body.getRotationPeriodHours());
        assertEquals(23.44f, body.getAxialTiltDegrees());
        assertEquals("terra.jpg", body.getTexture());
        assertSame(blue, body.getFallbackColor());
        assertTrue(body.getSatellites().isEmpty());
    }

    @Test
    void satellitesAreKeptInOrderAndImmutable() {
        CelestialBody moon = CelestialBody.builder("Lua").build();
        CelestialBody phobos = CelestialBody.builder("Fobos").build();
        CelestialBody planet = CelestialBody.builder("Planeta").satellite(moon).satellite(phobos).build();

        assertEquals(List.of(moon, phobos), planet.getSatellites());
        assertThrows(UnsupportedOperationException.class, () -> planet.getSatellites().add(moon));
    }

    @Test
    void builderRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> CelestialBody.builder(" "));
        assertThrows(IllegalArgumentException.class, () -> CelestialBody.builder(null));
        assertThrows(IllegalArgumentException.class, () -> CelestialBody.builder("X").radius(0f));
        assertThrows(IllegalArgumentException.class, () -> CelestialBody.builder("X").orbitalDistance(-1f));
        assertThrows(IllegalArgumentException.class, () -> CelestialBody.builder("X").orbitalPeriodDays(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> CelestialBody.builder("X").rotationPeriodHours(Double.POSITIVE_INFINITY));
        assertThrows(NullPointerException.class, () -> CelestialBody.builder("X").satellite(null));
    }

    @Test
    void colorChannelsMustBeInUnitInterval() {
        assertThrows(IllegalArgumentException.class, () -> new Rgb(1.1f, 0f, 0f));
        assertThrows(IllegalArgumentException.class, () -> new Rgb(0f, -0.1f, 0f));
        assertThrows(IllegalArgumentException.class, () -> new Rgb(0f, 0f, Float.NaN));
    }

    private static void assertInTurnRange(double angle) {
        assertTrue(angle >= 0.0 && angle < 360.0, "ângulo fora de [0, 360): " + angle);
    }
}
