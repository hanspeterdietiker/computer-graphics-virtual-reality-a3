package br.unifacs.a3.sistemasolar.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.render.CelestialTransforms;
import br.unifacs.a3.sistemasolar.render.Scene;
import java.awt.event.KeyEvent;
import java.util.List;
import org.junit.jupiter.api.Test;

class FrameUpdaterTest {

    private final Scene scene = Scene.solarSystem();
    private final CameraFocus focus = new CameraFocus(scene.camera(), scene.sun());
    private final InputController input = new InputController(scene, focus, () -> { });
    private final FrameUpdater updater = new FrameUpdater(input, scene.clock(), focus);

    @Test
    void frameAdvancesClockByDeltaTime() {
        updater.update(0.5);
        assertEquals(5.0, scene.clock().getDays(), 1e-9);
    }

    @Test
    void exposesFocusedBodyForHud() {
        assertTrue(updater.focusedBody().isEmpty());
        input.keyPressed(KeyEvent.VK_4, '4');
        updater.update(1.0 / 60.0);
        assertEquals("Marte", updater.focusedBody().orElseThrow().getName());
    }

    @Test
    void focusUsesTimeOfCurrentFrameSoTargetDoesNotLag() {
        input.keyPressed(KeyEvent.VK_3, '3');
        for (int frame = 0; frame < 60; frame++) {
            updater.update(1.0 / 60.0);
        }
        CelestialBody earth = scene.sun().getSatellites().get(2);
        Vec3 earthNow = CelestialTransforms.worldPosition(List.of(scene.sun(), earth), scene.clock().getDays());
        assertEquals(0f, scene.camera().getTarget().subtract(earthNow).length(), 1e-3f);
    }
}
