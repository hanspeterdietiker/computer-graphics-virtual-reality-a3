package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class HudTest {

    @Test
    void statusShowsFpsDateSpeedAndFocus() {
        HudStatus status = new HudStatus(59.6, 730.5, 10, false, "Terra");
        assertEquals(List.of(
                "FPS: 60",
                "Tempo: 730,5 dias (2,00 anos)",
                "Velocidade: 10 dias/s",
                "Foco: Terra"), status.lines());
    }

    @Test
    void statusMarksPauseAndShowsSlowSpeedsWithDecimals() {
        List<String> lines = new HudStatus(30, 0, 0.125, true, HudStatus.FREE_CAMERA).lines();
        assertEquals("Velocidade: 0,125 dias/s (pausado)", lines.get(2));
        assertEquals("Foco: livre", lines.get(3));
    }

    @Test
    void helpListsEveryControlWhenVisible() {
        String help = String.join(" ", HudHelp.lines(true));
        for (String key : List.of("girar", "mover", "zoom", "0-8", "Espaço", "+ / -", "O:", "L:", "R:", "H:", "Esc")) {
            assertTrue(help.contains(key), "ajuda sem " + key);
        }
    }

    @Test
    void hiddenHelpKeepsOnlyHintToShowIt() {
        assertEquals(List.of("H: mostrar ajuda"), HudHelp.lines(false));
    }

    @Test
    void helpStartsVisibleAndToggles() {
        ViewOptions options = new ViewOptions();
        assertTrue(options.isHelpVisible());
        options.toggleHelp();
        assertFalse(options.isHelpVisible());
    }

    @Test
    void fpsCounterAveragesOverHalfSecondSamples() {
        FpsCounter counter = new FpsCounter();
        assertEquals(0.0, counter.framesPerSecond());
        for (int i = 0; i < 31; i++) {
            counter.frame(1.0 / 60.0);
        }
        assertEquals(60.0, counter.framesPerSecond(), 1e-6);
        for (int i = 0; i < 16; i++) {
            counter.frame(1.0 / 30.0);
        }
        assertEquals(30.0, counter.framesPerSecond(), 1e-6);
    }

    @Test
    void glyphsSplitLineIntoSingleCharacters() {
        assertEquals(List.of("F", "P", "S", ":", " ", "6", "0"), Hud.glyphs("FPS: 60"));
    }

    @Test
    void textCacheKeysStayBoundedAsSimulationTimeAdvances() {
        Set<String> cacheKeys = new HashSet<>();
        for (int frame = 0; frame < 100_000; frame++) {
            HudStatus status = new HudStatus(55 + frame % 10, frame * 0.17, 10, frame % 2 == 0, "Terra");
            status.lines().forEach(line -> cacheKeys.addAll(Hud.glyphs(line)));
        }
        HudHelp.lines(true).forEach(line -> cacheKeys.addAll(Hud.glyphs(line)));
        assertTrue(cacheKeys.size() < 100, "chaves distintas no cache de texto: " + cacheKeys.size());
    }

    @Test
    void linesStackDownwardFromFirstBaseline() {
        assertEquals(500, Hud.lineBaseline(500, 0));
        assertEquals(500 - 2 * Hud.LINE_HEIGHT, Hud.lineBaseline(500, 2));
    }

    @Test
    void rendererReportsSimulationStateAndFocusedBody() {
        Scene scene = Scene.solarSystem();
        CelestialBody earth = scene.sun().getSatellites().get(2);
        FrameController focusedOnEarth = new FrameController() {
            @Override
            public void update(double deltaSeconds) {
                scene.clock().advance(deltaSeconds);
            }

            @Override
            public Optional<CelestialBody> focusedBody() {
                return Optional.of(earth);
            }
        };
        Renderer renderer = new Renderer(scene, RenderSettings.DEFAULT, focusedOnEarth);
        scene.clock().advance(2.0);
        scene.clock().pause();

        HudStatus status = renderer.hudStatus();

        assertEquals(20.0, status.days(), 1e-9);
        assertEquals(10.0, status.daysPerSecond());
        assertTrue(status.paused());
        assertEquals("Terra", status.focus());
    }

    @Test
    void rendererWithoutFocusShowsFreeCamera() {
        assertEquals(HudStatus.FREE_CAMERA, new Renderer().hudStatus().focus());
    }
}
