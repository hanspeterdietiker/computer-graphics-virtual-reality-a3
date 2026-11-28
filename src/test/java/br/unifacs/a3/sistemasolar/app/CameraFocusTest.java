package br.unifacs.a3.sistemasolar.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.camera.Camera;
import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.SolarSystemCatalog;
import br.unifacs.a3.sistemasolar.render.CelestialTransforms;
import java.util.List;
import org.junit.jupiter.api.Test;

class CameraFocusTest {

    private static final float TOLERANCE = 1e-3f;
    private static final double FRAME = 1.0 / 60.0;

    private final CelestialBody sun = SolarSystemCatalog.createSun();
    private final CelestialBody earth = sun.getSatellites().get(2);
    private final Camera camera = new Camera();
    private final CameraFocus focus = new CameraFocus(camera, sun);

    @Test
    void startsWithoutFocus() {
        assertTrue(focus.focusedBody().isEmpty());
        focus.update(10, FRAME);
        assertEquals(Vec3.ZERO, camera.getTarget());
    }

    @Test
    void indexZeroIsSunAndOneToEightArePlanets() {
        focus.focusOn(0);
        assertEquals("Sol", focus.focusedBody().orElseThrow().getName());
        focus.focusOn(1);
        assertEquals("Mercúrio", focus.focusedBody().orElseThrow().getName());
        focus.focusOn(8);
        assertEquals("Netuno", focus.focusedBody().orElseThrow().getName());
    }

    @Test
    void invalidIndexKeepsCurrentFocus() {
        focus.focusOn(3);
        focus.focusOn(9);
        focus.focusOn(-1);
        assertEquals("Terra", focus.focusedBody().orElseThrow().getName());
    }

    @Test
    void transitionMovesTargetLinearlyOverHalfSecond() {
        double days = 40;
        Vec3 earthPosition = earthPosition(days);
        focus.focusOn(3);

        focus.update(days, 0.25);
        assertVec(Vec3.ZERO.lerp(earthPosition, 0.5f), camera.getTarget());

        focus.update(days, 0.25);
        assertVec(earthPosition, camera.getTarget());
    }

    @Test
    void distanceGoesToEightTimesTheRadius() {
        focus.focusOn(3);
        float start = camera.getDistance();
        focus.update(0, 0.25);
        assertEquals((start + 8f) / 2f, camera.getDistance(), TOLERANCE);
        focus.update(0, 0.25);
        assertEquals(earth.getRadius() * 8f, camera.getDistance(), TOLERANCE);
    }

    @Test
    void afterTransitionTargetFollowsBodyEveryFrame() {
        focus.focusOn(3);
        double days = 0;
        for (int frame = 0; frame < 120; frame++) {
            days += 0.5;
            focus.update(days, FRAME);
        }
        assertVec(earthPosition(days), camera.getTarget());
    }

    @Test
    void userZoomIsKeptAfterTransition() {
        focus.focusOn(3);
        focus.update(0, 1.0);
        camera.zoom(5);
        float zoomed = camera.getDistance();
        focus.update(1, FRAME);
        assertEquals(zoomed, camera.getDistance());
    }

    @Test
    void worldPositionUsesSameCompositionAsRendering() {
        double days = 123.4;
        Vec3 expected = CelestialTransforms.orbit(sun, days)
                .multiply(CelestialTransforms.orbit(earth, days))
                .transformPoint(Vec3.ZERO);
        assertVec(expected, CelestialTransforms.worldPosition(List.of(sun, earth), days));
        assertEquals(earth.getOrbitalDistance(), expected.length(), TOLERANCE);
    }

    @Test
    void moonWorldPositionIsEarthPlusMoonOrbit() {
        double days = 12.0;
        CelestialBody moon = earth.getSatellites().get(0);
        Vec3 moonPosition = CelestialTransforms.worldPosition(List.of(sun, earth, moon), days);
        assertEquals(moon.getOrbitalDistance(), moonPosition.subtract(earthPosition(days)).length(), TOLERANCE);
    }

    @Test
    void releaseStopsFollowing() {
        focus.focusOn(3);
        focus.update(0, 1.0);
        focus.release();
        Vec3 target = camera.getTarget();
        focus.update(100, FRAME);
        assertEquals(target, camera.getTarget());
        assertTrue(focus.focusedBody().isEmpty());
    }

    @Test
    void refocusStartsNewTransitionFromCurrentTarget() {
        focus.focusOn(3);
        focus.update(0, 1.0);
        Vec3 earthTarget = camera.getTarget();
        focus.focusOn(0);
        focus.update(0, 0.25);
        assertVec(earthTarget.lerp(Vec3.ZERO, 0.5f), camera.getTarget());
    }

    private Vec3 earthPosition(double days) {
        return CelestialTransforms.worldPosition(List.of(sun, earth), days);
    }

    private static void assertVec(Vec3 expected, Vec3 actual) {
        assertEquals(expected.x(), actual.x(), TOLERANCE, "x de " + actual);
        assertEquals(expected.y(), actual.y(), TOLERANCE, "y de " + actual);
        assertEquals(expected.z(), actual.z(), TOLERANCE, "z de " + actual);
    }
}
