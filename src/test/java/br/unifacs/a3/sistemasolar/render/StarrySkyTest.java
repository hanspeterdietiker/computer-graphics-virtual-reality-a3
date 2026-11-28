package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.camera.Camera;
import br.unifacs.a3.sistemasolar.math.Mat4;
import br.unifacs.a3.sistemasolar.math.Vec3;
import org.junit.jupiter.api.Test;

class StarrySkyTest {

    private static final float TOLERANCE = 1e-3f;
    private static final Vec3 SKY_DIRECTION = new Vec3(0.3f, 0.5f, -0.81f).normalize();

    private final Camera camera = new Camera();

    @Test
    void skyIsCenteredOnTheCamera() {
        camera.pan(15, -7);
        camera.zoom(-3);
        Vec3 centerInEyeSpace = camera.view().multiply(StarrySky.transform(camera.eye())).transformPoint(Vec3.ZERO);
        assertEquals(0f, centerInEyeSpace.length(), TOLERANCE);
    }

    @Test
    void panAndZoomDoNotMoveTheBackground() {
        Vec3 before = skyPointSeenFromCamera();
        camera.pan(40, 25);
        camera.zoom(5);
        Vec3 after = skyPointSeenFromCamera();
        assertEquals(0f, before.subtract(after).length(), TOLERANCE);
    }

    @Test
    void rotationMovesTheBackground() {
        Vec3 before = skyPointSeenFromCamera();
        camera.orbit(30, 10);
        Vec3 after = skyPointSeenFromCamera();
        assertTrue(before.subtract(after).length() > 0.1f);
    }

    @Test
    void skyFitsInsideFarPlane() {
        assertEquals(900f, StarrySky.RADIUS);
        assertTrue(StarrySky.RADIUS < Camera.FAR);
    }

    @Test
    void milkyWayTextureIsOnTheClasspath() {
        assertTrue(TextureManager.resourceFor(StarrySky.TEXTURE).isPresent());
    }

    @Test
    void skyIsMirroredInXSoTextureReadsCorrectlyFromInside() {
        Mat4 sky = StarrySky.transform(Vec3.ZERO);
        assertEquals(-StarrySky.RADIUS, sky.get(0, 0));
        assertEquals(StarrySky.RADIUS, sky.get(1, 1));
        assertEquals(StarrySky.RADIUS, sky.get(2, 2));
    }

    private Vec3 skyPointSeenFromCamera() {
        Mat4 skyInEyeSpace = camera.view().multiply(StarrySky.transform(camera.eye()));
        return skyInEyeSpace.transformPoint(SKY_DIRECTION).normalize();
    }
}
