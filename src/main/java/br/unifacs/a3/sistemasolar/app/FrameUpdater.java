package br.unifacs.a3.sistemasolar.app;

import br.unifacs.a3.sistemasolar.modelo.SimulationClock;
import java.util.Objects;
import java.util.function.DoubleConsumer;

public final class FrameUpdater implements DoubleConsumer {

    private final InputController input;
    private final SimulationClock clock;
    private final CameraFocus focus;

    public FrameUpdater(InputController input, SimulationClock clock, CameraFocus focus) {
        this.input = Objects.requireNonNull(input, "input");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.focus = Objects.requireNonNull(focus, "focus");
    }

    @Override
    public void accept(double deltaSeconds) {
        input.applyPending();
        clock.advance(deltaSeconds);
        focus.update(clock.getDays(), deltaSeconds);
    }
}
