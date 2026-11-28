package br.unifacs.a3.sistemasolar.modelo;

public final class SimulationClock {

    public static final double DEFAULT_DAYS_PER_SECOND = 10.0;
    public static final double MIN_DAYS_PER_SECOND = 0.125;
    public static final double MAX_DAYS_PER_SECOND = 512.0;
    static final double SPEED_STEP = 2.0;

    private double days;
    private double daysPerSecond = DEFAULT_DAYS_PER_SECOND;
    private boolean paused;

    public void advance(double deltaSeconds) {
        if (!(deltaSeconds >= 0.0 && Double.isFinite(deltaSeconds))) {
            throw new IllegalArgumentException("O intervalo de tempo deve ser finito e não negativo: " + deltaSeconds);
        }
        if (!paused) {
            days += deltaSeconds * daysPerSecond;
        }
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        paused = false;
    }

    public void togglePause() {
        paused = !paused;
    }

    public void speedUp() {
        daysPerSecond = Math.min(daysPerSecond * SPEED_STEP, MAX_DAYS_PER_SECOND);
    }

    public void slowDown() {
        daysPerSecond = Math.max(daysPerSecond / SPEED_STEP, MIN_DAYS_PER_SECOND);
    }

    public void reset() {
        days = 0.0;
        daysPerSecond = DEFAULT_DAYS_PER_SECOND;
        paused = false;
    }

    public double getDays() {
        return days;
    }

    public double getDaysPerSecond() {
        return daysPerSecond;
    }

    public boolean isPaused() {
        return paused;
    }
}
