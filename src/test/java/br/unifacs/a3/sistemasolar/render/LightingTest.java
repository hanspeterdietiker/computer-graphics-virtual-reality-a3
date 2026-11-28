package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import org.junit.jupiter.api.Test;

class LightingTest {

    private final Scene scene = Scene.solarSystem();
    private final Renderer renderer = new Renderer(scene, RenderSettings.DEFAULT, deltaSeconds -> { });

    @Test
    void sunLightIsPointLightAtOrigin() {
        assertArrayEquals(new float[] {0f, 0f, 0f, 1f}, Lighting.SUN_POSITION_HOMOGENEOUS);
    }

    @Test
    void nightSideOnlyGetsFaintAmbientLight() {
        assertEquals(0.05f, Lighting.AMBIENT_INTENSITY);
        assertArrayEquals(new float[] {0.05f, 0.05f, 0.05f, 1f}, Lighting.sceneAmbient());
        assertArrayEquals(new float[] {0f, 0f, 0f, 1f}, Lighting.NO_LIGHT);
    }

    @Test
    void planetsAndMoonAreLitButSunIsNot() {
        assertFalse(renderer.isLitByTheSun(scene.sun()));
        for (CelestialBody planet : scene.sun().getSatellites()) {
            assertTrue(renderer.isLitByTheSun(planet), planet.getName());
            planet.getSatellites().forEach(moon -> assertTrue(renderer.isLitByTheSun(moon), moon.getName()));
        }
    }

    @Test
    void togglingLightingTurnsItOffForEveryBody() {
        scene.viewOptions().toggleLighting();
        CelestialBody earth = scene.sun().getSatellites().get(2);
        assertFalse(renderer.isLitByTheSun(earth));
        scene.viewOptions().toggleLighting();
        assertTrue(renderer.isLitByTheSun(earth));
    }

    @Test
    void lightingStartsEnabled() {
        assertTrue(new ViewOptions().isLightingEnabled());
    }
}
