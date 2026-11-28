package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.math.Mat4;
import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.SolarSystemCatalog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CelestialTransformsTest {

    private static final float TOLERANCE = 1e-3f;

    private final CelestialBody sun = SolarSystemCatalog.createSun();
    private final CelestialBody earth = planet("Terra");
    private final CelestialBody moon = earth.getSatellites().get(0);

    @Test
    void sunStaysAtOrigin() {
        assertVec(Vec3.ZERO, CelestialTransforms.orbit(sun, 0).transformPoint(Vec3.ZERO));
        assertVec(Vec3.ZERO, CelestialTransforms.orbit(sun, 1234.5).transformPoint(Vec3.ZERO));
    }

    @Test
    void orbitPlacesBodyAtOrbitalDistance() {
        for (CelestialBody planet : sun.getSatellites()) {
            Vec3 position = CelestialTransforms.orbit(planet, 77.7).transformPoint(Vec3.ZERO);
            assertEquals(planet.getOrbitalDistance(), position.length(), TOLERANCE, planet.getName());
            assertEquals(0f, position.y(), TOLERANCE, planet.getName());
        }
    }

    @Test
    void earthAfterQuarterYearIsOnNegativeZ() {
        assertVec(new Vec3(0, 0, -18), CelestialTransforms.orbit(earth, 365.26 / 4).transformPoint(Vec3.ZERO));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, 10, 200, 5000})
    void planetsOrbitCounterClockwiseSeenFromAbove(double days) {
        for (CelestialBody planet : sun.getSatellites()) {
            Vec3 before = CelestialTransforms.orbit(planet, days).transformPoint(Vec3.ZERO);
            Vec3 after = CelestialTransforms.orbit(planet, days + 1).transformPoint(Vec3.ZERO);
            assertTrue(before.cross(after).y() > 0f, planet.getName() + " orbita no sentido horário");
        }
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, 3.5, 91.3, 400})
    void moonFollowsEarthAtFixedDistance(double days) {
        Mat4 earthFrame = CelestialTransforms.orbit(earth, days);
        Mat4 moonFrame = earthFrame.multiply(CelestialTransforms.orbit(moon, days));

        Vec3 earthCenter = earthFrame.transformPoint(Vec3.ZERO);
        Vec3 moonCenter = moonFrame.transformPoint(Vec3.ZERO);

        assertEquals(moon.getOrbitalDistance(), moonCenter.subtract(earthCenter).length(), TOLERANCE);
        assertEquals(0f, moonCenter.y(), TOLERANCE);
    }

    @Test
    void moonDoesNotInheritEarthRotationTiltOrScale() {
        double days = 3.0;
        Mat4 moonFrame = CelestialTransforms.orbit(earth, days).multiply(CelestialTransforms.orbit(moon, days));
        Mat4 wrongFrame = CelestialTransforms.orbit(earth, days)
                .multiply(CelestialTransforms.local(earth, days))
                .multiply(CelestialTransforms.orbit(moon, days));

        Vec3 moonOffset = moonFrame.transformPoint(Vec3.ZERO)
                .subtract(CelestialTransforms.orbit(earth, days).transformPoint(Vec3.ZERO));
        assertEquals(0f, moonOffset.y(), TOLERANCE);
        assertTrue(wrongFrame.transformPoint(Vec3.ZERO).subtract(moonFrame.transformPoint(Vec3.ZERO)).length() > 0.1f);
    }

    @Test
    void localScaleMatchesRadius() {
        for (CelestialBody planet : sun.getSatellites()) {
            Vec3 surface = CelestialTransforms.local(planet, 10).transformPoint(Vec3.UNIT_Y);
            assertEquals(planet.getRadius(), surface.length(), TOLERANCE, planet.getName());
        }
    }

    @Test
    void uranusSpinAxisIsTiltedAlmostSideways() {
        CelestialBody uranus = planet("Urano");
        Vec3 axis = CelestialTransforms.local(uranus, 42).transformDirection(Vec3.UNIT_Y).normalize();
        double tilt = Math.toDegrees(Math.acos(axis.dot(Vec3.UNIT_Y)));
        assertEquals(97.77, tilt, 1e-3);
    }

    @Test
    void spinAxisDoesNotChangeWithRotation() {
        Vec3 axisAtStart = CelestialTransforms.local(earth, 0).transformDirection(Vec3.UNIT_Y);
        Vec3 axisLater = CelestialTransforms.local(earth, 123.4).transformDirection(Vec3.UNIT_Y);
        assertVec(axisAtStart, axisLater);
    }

    @Test
    void rotationUsesVisualFactor() {
        Vec3 equatorPoint = Vec3.UNIT_X;
        double daysForQuarterVisualTurn = 23.93 / 24 / 4 / CelestialTransforms.ROTATION_VISUAL_FACTOR;
        CelestialBody untilted = CelestialBody.builder("Sem inclinação").rotationPeriodHours(23.93).build();
        assertVec(new Vec3(0, 0, -1),
                CelestialTransforms.local(untilted, daysForQuarterVisualTurn).transformPoint(equatorPoint));
    }

    private CelestialBody planet(String name) {
        return sun.getSatellites().stream()
                .filter(body -> body.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private static void assertVec(Vec3 expected, Vec3 actual) {
        assertEquals(expected.x(), actual.x(), TOLERANCE, "x de " + actual);
        assertEquals(expected.y(), actual.y(), TOLERANCE, "y de " + actual);
        assertEquals(expected.z(), actual.z(), TOLERANCE, "z de " + actual);
    }
}
