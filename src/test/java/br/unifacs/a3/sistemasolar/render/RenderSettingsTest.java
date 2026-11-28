package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class RenderSettingsTest {

    @Test
    void noArgumentsMeansDefaultSettings() {
        assertEquals(RenderSettings.DEFAULT, RenderSettings.fromArguments(List.of()));
        assertEquals(new RenderSettings(false, false), RenderSettings.DEFAULT);
    }

    @Test
    void flagsEnableWireframeAndDebugGl() {
        assertEquals(new RenderSettings(true, false), RenderSettings.fromArguments(List.of("--wireframe")));
        assertEquals(new RenderSettings(false, true), RenderSettings.fromArguments(List.of("--debug-gl")));
        assertEquals(new RenderSettings(true, true),
                RenderSettings.fromArguments(List.of("--debug-gl", "--wireframe")));
    }

    @Test
    void unknownArgumentsAreIgnored() {
        assertEquals(RenderSettings.DEFAULT, RenderSettings.fromArguments(List.of("--outro", "x")));
    }

    @Test
    void vsyncIsOffSoFpsAnimatorHolds60FramesPerSecond() {
        assertEquals(0, Renderer.SWAP_INTERVAL_WITHOUT_VSYNC);
    }
}
