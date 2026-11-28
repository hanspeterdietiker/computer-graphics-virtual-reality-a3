package br.unifacs.a3.sistemasolar.app;

import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.SimulationClock;
import br.unifacs.a3.sistemasolar.render.FrameController;
import java.util.Objects;
import java.util.Optional;

public final class FrameUpdater implements FrameController {

    private final InputController input;
    private final SimulationClock clock;
    private final CameraFocus focus;

    public FrameUpdater(InputController input, SimulationClock clock, CameraFocus focus) {
        this.input = Objects.requireNonNull(input, "input");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.focus = Objects.requireNonNull(focus, "focus");
    }

    @Override
    public void update(double deltaSeconds) {
        input.applyPending();
        clock.advance(deltaSeconds);
        focus.update(clock.getDays(), deltaSeconds);
    }

    @Override
    public Optional<CelestialBody> focusedBody() {
        return focus.focusedBody();
    }
}
