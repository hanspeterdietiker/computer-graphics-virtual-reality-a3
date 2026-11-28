package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.camera.Camera;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.SimulationClock;
import br.unifacs.a3.sistemasolar.modelo.SolarSystemCatalog;
import java.util.Objects;

public record Scene(CelestialBody sun, Camera camera, SimulationClock clock, ViewOptions viewOptions) {

    public Scene {
        Objects.requireNonNull(sun, "sun");
        Objects.requireNonNull(camera, "camera");
        Objects.requireNonNull(clock, "clock");
        Objects.requireNonNull(viewOptions, "viewOptions");
    }

    public static Scene solarSystem() {
        return new Scene(SolarSystemCatalog.createSun(), new Camera(), new SimulationClock(), new ViewOptions());
    }
}
