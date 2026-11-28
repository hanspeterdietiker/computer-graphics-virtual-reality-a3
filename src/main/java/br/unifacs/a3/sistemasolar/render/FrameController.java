package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import java.util.Optional;

@FunctionalInterface
public interface FrameController {

    void update(double deltaSeconds);

    default Optional<CelestialBody> focusedBody() {
        return Optional.empty();
    }
}
