package br.unifacs.a3.sistemasolar.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.app.InputController.Command;
import br.unifacs.a3.sistemasolar.camera.Camera;
import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.SimulationClock;
import br.unifacs.a3.sistemasolar.render.Scene;
import java.awt.event.KeyEvent;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class InputControllerTest {

    private static final float TOLERANCE = 1e-4f;

    private final Scene scene = Scene.solarSystem();
    private final Camera camera = scene.camera();
    private final SimulationClock clock = scene.clock();
    private final AtomicInteger exitRequests = new AtomicInteger();
    private final CameraFocus focus = new CameraFocus(camera, scene.sun());
    private final InputController input = new InputController(scene, focus, exitRequests::incrementAndGet);

    @Test
    void inputIsOnlyAppliedWhenFrameAppliesIt() {
        input.rotateDrag(100, 0);
        input.wheel(1);
        input.keyPressed(KeyEvent.VK_SPACE, ' ');

        assertEquals(Camera.INITIAL_YAW_DEGREES, camera.getYawDegrees());
        assertEquals(Camera.INITIAL_DISTANCE, camera.getDistance());
        assertFalse(clock.isPaused());

        input.applyPending();

        assertEquals(360f - 100 * InputController.ROTATE_DEGREES_PER_PIXEL, camera.getYawDegrees(), TOLERANCE);
        assertEquals(Camera.INITIAL_DISTANCE * 1.1f, camera.getDistance(), 1e-3f);
        assertTrue(clock.isPaused());
    }

    @Test
    void pendingInputIsConsumedOnce() {
        input.rotateDrag(10, 10);
        input.applyPending();
        float yaw = camera.getYawDegrees();
        float pitch = camera.getPitchDegrees();

        input.applyPending();

        assertEquals(yaw, camera.getYawDegrees());
        assertEquals(pitch, camera.getPitchDegrees());
    }

    @Test
    void dragsAccumulateBetweenFrames() {
        input.rotateDrag(0, 10);
        input.rotateDrag(0, 20);
        input.applyPending();
        assertEquals(Camera.INITIAL_PITCH_DEGREES + 30 * InputController.ROTATE_DEGREES_PER_PIXEL,
                camera.getPitchDegrees(), TOLERANCE);
    }

    @Test
    void panIsProportionalToDistance() {
        Vec3 nearPan = panTargetOffset(20f, 100);
        Vec3 farPan = panTargetOffset(200f, 100);
        assertEquals(10f * nearPan.length(), farPan.length(), 1e-3f);
        assertEquals(100 * InputController.PAN_PER_PIXEL_PER_DISTANCE * 20f, nearPan.length(), 1e-3f);
    }

    @Test
    void draggingRightMovesTargetToScreenLeft() {
        Vec3 offset = panTargetOffset(50f, 40);
        assertTrue(offset.dot(camera.screenRight()) < 0f);
        assertEquals(0f, offset.dot(camera.screenUp()), TOLERANCE);
    }

    @Test
    void draggingDownMovesTargetUp() {
        camera.reset();
        input.panDrag(0, 40);
        input.applyPending();
        assertTrue(camera.getTarget().dot(camera.screenUp()) > 0f);
    }

    @Test
    void cameraKeepsRespondingWhileSimulationIsPaused() {
        input.keyPressed(KeyEvent.VK_SPACE, ' ');
        input.applyPending();
        double pausedDays = clock.getDays();

        input.rotateDrag(50, 0);
        input.applyPending();
        clock.advance(1.0);

        assertTrue(clock.isPaused());
        assertEquals(pausedDays, clock.getDays());
        assertEquals(360f - 50 * InputController.ROTATE_DEGREES_PER_PIXEL, camera.getYawDegrees(), TOLERANCE);
    }

    @Test
    void timeKeysControlClock() {
        input.keyPressed(KeyEvent.VK_ADD, '+');
        input.keyPressed(KeyEvent.VK_ADD, '+');
        input.keyPressed(KeyEvent.VK_SUBTRACT, '-');
        input.applyPending();
        assertEquals(SimulationClock.DEFAULT_DAYS_PER_SECOND * 2, clock.getDaysPerSecond(), 1e-9);
    }

    @Test
    void resetKeyRestoresCameraAndTime() {
        input.rotateDrag(80, 40);
        input.panDrag(30, 30);
        input.keyPressed(KeyEvent.VK_ADD, '+');
        input.applyPending();
        clock.advance(2.0);

        input.keyPressed(KeyEvent.VK_R, 'r');
        input.applyPending();

        assertEquals(0.0, clock.getDays());
        assertEquals(SimulationClock.DEFAULT_DAYS_PER_SECOND, clock.getDaysPerSecond());
        assertEquals(Vec3.ZERO, camera.getTarget());
        assertEquals(Camera.INITIAL_YAW_DEGREES, camera.getYawDegrees());
        assertEquals(Camera.INITIAL_PITCH_DEGREES, camera.getPitchDegrees());
    }

    @Test
    void lightingKeyTogglesLightingOnFrame() {
        assertTrue(scene.viewOptions().isLightingEnabled());
        input.keyPressed(KeyEvent.VK_L, 'l');
        assertTrue(scene.viewOptions().isLightingEnabled());

        input.applyPending();
        assertFalse(scene.viewOptions().isLightingEnabled());

        input.keyPressed(KeyEvent.VK_L, 'l');
        input.applyPending();
        assertTrue(scene.viewOptions().isLightingEnabled());
    }

    @Test
    void orbitsKeyTogglesOrbitLinesOnFrame() {
        input.keyPressed(KeyEvent.VK_O, 'o');
        assertTrue(scene.viewOptions().areOrbitsVisible());
        input.applyPending();
        assertFalse(scene.viewOptions().areOrbitsVisible());
    }

    @Test
    void digitKeysRequestFocusOnFrame() {
        input.keyPressed(KeyEvent.VK_3, '3');
        assertTrue(focus.focusedBody().isEmpty());
        input.applyPending();
        assertEquals("Terra", focus.focusedBody().orElseThrow().getName());

        input.keyPressed(KeyEvent.VK_NUMPAD0, '0');
        input.applyPending();
        assertEquals("Sol", focus.focusedBody().orElseThrow().getName());
    }

    @Test
    void panReleasesFocusButRotationAndZoomKeepIt() {
        input.keyPressed(KeyEvent.VK_5, '5');
        input.rotateDrag(20, 5);
        input.wheel(-2);
        input.applyPending();
        assertTrue(focus.focusedBody().isPresent());

        input.panDrag(10, 0);
        input.applyPending();
        assertTrue(focus.focusedBody().isEmpty());
    }

    @Test
    void resetReleasesFocus() {
        input.keyPressed(KeyEvent.VK_1, '1');
        input.applyPending();
        input.keyPressed(KeyEvent.VK_R, 'r');
        input.applyPending();
        assertTrue(focus.focusedBody().isEmpty());
    }

    @Test
    void focusKeysCoverZeroToEightOnBothKeyboards() {
        assertEquals(OptionalInt.of(0), InputController.focusIndexFor(KeyEvent.VK_0));
        assertEquals(OptionalInt.of(8), InputController.focusIndexFor(KeyEvent.VK_8));
        assertEquals(OptionalInt.of(4), InputController.focusIndexFor(KeyEvent.VK_NUMPAD4));
        assertEquals(OptionalInt.empty(), InputController.focusIndexFor(KeyEvent.VK_9));
        assertEquals(OptionalInt.empty(), InputController.focusIndexFor(KeyEvent.VK_NUMPAD9));
        assertEquals(OptionalInt.empty(), InputController.focusIndexFor(KeyEvent.VK_A));
    }

    @Test
    void helpKeyTogglesHelpOnFrame() {
        input.keyPressed(KeyEvent.VK_H, 'h');
        assertTrue(scene.viewOptions().isHelpVisible());
        input.applyPending();
        assertFalse(scene.viewOptions().isHelpVisible());
    }

    @Test
    void escapeRequestsExitImmediately() {
        input.keyPressed(KeyEvent.VK_ESCAPE, (char) 27);
        assertEquals(1, exitRequests.get());
    }

    @Test
    void keyMappingCoversMainKeyboardAndNumpad() {
        assertEquals(Optional.of(Command.SPEED_UP), InputController.commandFor(KeyEvent.VK_EQUALS, '='));
        assertEquals(Optional.of(Command.SPEED_UP), InputController.commandFor(KeyEvent.VK_EQUALS, '+'));
        assertEquals(Optional.of(Command.SPEED_UP), InputController.commandFor(KeyEvent.VK_PLUS, '+'));
        assertEquals(Optional.of(Command.SLOW_DOWN), InputController.commandFor(KeyEvent.VK_MINUS, '-'));
        assertEquals(Optional.of(Command.SLOW_DOWN), InputController.commandFor(KeyEvent.VK_SUBTRACT, '-'));
        assertEquals(Optional.of(Command.TOGGLE_PAUSE), InputController.commandFor(KeyEvent.VK_SPACE, ' '));
        assertEquals(Optional.of(Command.RESET), InputController.commandFor(KeyEvent.VK_R, 'r'));
        assertEquals(Optional.of(Command.TOGGLE_LIGHTING), InputController.commandFor(KeyEvent.VK_L, 'l'));
        assertEquals(Optional.of(Command.TOGGLE_ORBITS), InputController.commandFor(KeyEvent.VK_O, 'o'));
        assertEquals(Optional.of(Command.TOGGLE_HELP), InputController.commandFor(KeyEvent.VK_H, 'h'));
        assertEquals(Optional.empty(), InputController.commandFor(KeyEvent.VK_Q, 'q'));
    }

    private Vec3 panTargetOffset(float distance, int dragPixels) {
        camera.reset();
        camera.setDistance(distance);
        input.panDrag(dragPixels, 0);
        input.applyPending();
        return camera.getTarget();
    }
}
