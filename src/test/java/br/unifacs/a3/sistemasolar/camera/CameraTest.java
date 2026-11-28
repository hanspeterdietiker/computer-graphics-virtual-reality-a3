package br.unifacs.a3.sistemasolar.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.math.Mat4;
import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.SolarSystemCatalog;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class CameraTest {

    private static final float TOLERANCE = 1e-4f;
    private static final int ORBIT_SAMPLES = 360;

    private final Camera camera = new Camera();

    @Test
    void startsWithObliqueViewOfTheOrigin() {
        assertEquals(Vec3.ZERO, camera.getTarget());
        assertEquals(25f, camera.getPitchDegrees());
        assertEquals(Camera.INITIAL_DISTANCE, camera.getDistance());
    }

    @Test
    void eyeUsesSphericalCoordinatesAroundTarget() {
        camera.setTarget(new Vec3(1, 2, 3));
        camera.setYawDegrees(90);
        camera.setPitchDegrees(0);
        camera.setDistance(10);
        assertVec(new Vec3(11, 2, 3), camera.eye());

        camera.setYawDegrees(0);
        camera.setPitchDegrees(89);
        assertEquals(10f, camera.eye().subtract(camera.getTarget()).length(), TOLERANCE);
        assertTrue(camera.eye().y() > 11.9f);
    }

    @Test
    void eyeIsAlwaysAtDistanceFromTarget() {
        camera.setTarget(new Vec3(-5, 0, 7));
        camera.setYawDegrees(213);
        camera.setPitchDegrees(-40);
        camera.setDistance(37);
        assertEquals(37f, camera.eye().subtract(camera.getTarget()).length(), TOLERANCE);
    }

    @Test
    void viewIsLookAtFromEyeToTarget() {
        assertArrayEquals(Mat4.lookAt(camera.eye(), Vec3.ZERO, Vec3.UNIT_Y).toArray(), camera.view().toArray());
        Vec3 targetInView = camera.view().transformPoint(camera.getTarget());
        assertEquals(0f, targetInView.x(), TOLERANCE);
        assertEquals(0f, targetInView.y(), TOLERANCE);
        assertEquals(-camera.getDistance(), targetInView.z(), 1e-3f);
    }

    @Test
    void projectionIsPerspectiveWithScopeParameters() {
        assertArrayEquals(Mat4.perspective(45, 16.0 / 9.0, 0.1, 1000).toArray(),
                camera.projection(16.0 / 9.0).toArray());
    }

    @Test
    void projectionFollowsAspectRatioSoSpheresAreNotDistorted() {
        float[] wide = camera.projection(2.0).toArray();
        float[] square = camera.projection(1.0).toArray();
        assertEquals(square[5], wide[5], TOLERANCE);
        assertEquals(square[0] / 2f, wide[0], TOLERANCE);
    }

    @Test
    void pitchIsClampedToAvoidGimbalFlip() {
        camera.setPitchDegrees(120);
        assertEquals(Camera.MAX_PITCH_DEGREES, camera.getPitchDegrees());
        camera.setPitchDegrees(-120);
        assertEquals(Camera.MIN_PITCH_DEGREES, camera.getPitchDegrees());
    }

    @Test
    void distanceIsClamped() {
        camera.setDistance(0.5f);
        assertEquals(Camera.MIN_DISTANCE, camera.getDistance());
        camera.setDistance(5000f);
        assertEquals(Camera.MAX_DISTANCE, camera.getDistance());
    }

    @Test
    void yawWrapsAroundFullTurn() {
        camera.setYawDegrees(370);
        assertEquals(10f, camera.getYawDegrees(), TOLERANCE);
        camera.setYawDegrees(-90);
        assertEquals(270f, camera.getYawDegrees(), TOLERANCE);
        camera.setYawDegrees(-1e-7f);
        assertTrue(camera.getYawDegrees() >= 0f && camera.getYawDegrees() < 360f);
    }

    @Test
    void rejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException.class, () -> camera.setPitchDegrees(Float.NaN));
        assertThrows(IllegalArgumentException.class, () -> camera.setYawDegrees(Float.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> camera.setDistance(Float.NaN));
        assertThrows(NullPointerException.class, () -> camera.setTarget(null));
    }

    @Test
    void resetRestoresInitialPose() {
        camera.setTarget(new Vec3(4, 4, 4));
        camera.setYawDegrees(100);
        camera.setPitchDegrees(-10);
        camera.setDistance(20);
        camera.reset();
        assertEquals(Vec3.ZERO, camera.getTarget());
        assertEquals(Camera.INITIAL_YAW_DEGREES, camera.getYawDegrees());
        assertEquals(Camera.INITIAL_PITCH_DEGREES, camera.getPitchDegrees());
        assertEquals(Camera.INITIAL_DISTANCE, camera.getDistance());
    }

    @Test
    void orbitAddsToYawAndPitchWithinLimits() {
        camera.orbit(30, 10);
        assertEquals(30f, camera.getYawDegrees(), TOLERANCE);
        assertEquals(35f, camera.getPitchDegrees(), TOLERANCE);
        camera.orbit(0, 500);
        assertEquals(Camera.MAX_PITCH_DEGREES, camera.getPitchDegrees());
    }

    @Test
    void zoomMultipliesDistanceByFactorPerStep() {
        camera.setDistance(100);
        camera.zoom(1);
        assertEquals(110f, camera.getDistance(), TOLERANCE);
        camera.zoom(-2);
        assertEquals(100f / 1.1f, camera.getDistance(), 1e-3f);
        camera.zoom(1000);
        assertEquals(Camera.MAX_DISTANCE, camera.getDistance());
    }

    @Test
    void screenAxesAreOrthonormalAndPerpendicularToViewDirection() {
        camera.orbit(37, -12);
        Vec3 right = camera.screenRight();
        Vec3 up = camera.screenUp();
        Vec3 forward = camera.getTarget().subtract(camera.eye()).normalize();
        assertEquals(1f, right.length(), TOLERANCE);
        assertEquals(1f, up.length(), TOLERANCE);
        assertEquals(0f, right.dot(up), TOLERANCE);
        assertEquals(0f, right.dot(forward), TOLERANCE);
        assertEquals(0f, up.dot(forward), TOLERANCE);
    }

    @Test
    void screenAxesMatchViewMatrixRows() {
        camera.orbit(80, 15);
        float[] view = camera.view().toArray();
        assertVec(new Vec3(view[0], view[4], view[8]), camera.screenRight());
        assertVec(new Vec3(view[1], view[5], view[9]), camera.screenUp());
    }

    @Test
    void panMovesTargetAndEyeInScreenPlane() {
        Vec3 eyeBefore = camera.eye();
        Vec3 right = camera.screenRight();
        Vec3 up = camera.screenUp();
        camera.pan(3, -2);
        Vec3 expectedOffset = right.scale(3).add(up.scale(-2));
        assertVec(expectedOffset, camera.getTarget());
        assertVec(eyeBefore.add(expectedOffset), camera.eye());
    }

    @ParameterizedTest(name = "aspect {0}")
    @ValueSource(doubles = {16.0 / 9.0, 4.0 / 3.0})
    void initialPoseShowsTheWholeSolarSystem(double aspectRatio) {
        Mat4 viewProjection = camera.projection(aspectRatio).multiply(camera.view());
        float outermost = outermostExtent(SolarSystemCatalog.createSun());
        for (int k = 0; k < ORBIT_SAMPLES; k++) {
            double angle = 2 * Math.PI * k / ORBIT_SAMPLES;
            Vec3 point = new Vec3((float) (outermost * Math.cos(angle)), 0f, (float) (outermost * Math.sin(angle)));
            assertInsideClipVolume(viewProjection.transformPoint(point), point);
        }
    }

    @Test
    void maximumZoomOutStaysInsideFarPlane() {
        camera.setDistance(Camera.MAX_DISTANCE);
        float outermost = outermostExtent(SolarSystemCatalog.createSun());
        assertTrue(Camera.MAX_DISTANCE + outermost < Camera.FAR);
    }

    private static float outermostExtent(CelestialBody sun) {
        float extent = sun.getRadius();
        for (CelestialBody planet : sun.getSatellites()) {
            extent = Math.max(extent, planet.getOrbitalDistance() + planet.getRadius());
        }
        return extent;
    }

    private static void assertInsideClipVolume(Vec3 ndc, Vec3 point) {
        assertTrue(Math.abs(ndc.x()) <= 1f && Math.abs(ndc.y()) <= 1f && Math.abs(ndc.z()) <= 1f,
                "ponto " + point + " fica fora da tela: ndc " + ndc);
    }

    private static void assertVec(Vec3 expected, Vec3 actual) {
        assertEquals(expected.x(), actual.x(), TOLERANCE, "x de " + actual);
        assertEquals(expected.y(), actual.y(), TOLERANCE, "y de " + actual);
        assertEquals(expected.z(), actual.z(), TOLERANCE, "z de " + actual);
    }
}
