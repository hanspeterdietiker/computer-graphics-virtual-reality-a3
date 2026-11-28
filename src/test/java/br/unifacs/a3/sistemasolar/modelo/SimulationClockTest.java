package br.unifacs.a3.sistemasolar.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SimulationClockTest {

    private static final double TOLERANCE = 1e-9;

    private final SimulationClock clock = new SimulationClock();

    @Test
    void startsAtDayZeroRunningAtTenDaysPerSecond() {
        assertEquals(0.0, clock.getDays());
        assertEquals(10.0, clock.getDaysPerSecond());
        assertFalse(clock.isPaused());
    }

    @Test
    void advanceAddsElapsedSecondsTimesSpeed() {
        clock.advance(0.5);
        assertEquals(5.0, clock.getDays(), TOLERANCE);
    }

    @ParameterizedTest(name = "{0} FPS")
    @ValueSource(ints = {30, 60, 144})
    void oneSecondReachesSameDayAtAnyFrameRate(int framesPerSecond) {
        for (int frame = 0; frame < framesPerSecond; frame++) {
            clock.advance(1.0 / framesPerSecond);
        }
        assertEquals(SimulationClock.DEFAULT_DAYS_PER_SECOND, clock.getDays(), 1e-9);
    }

    @Test
    void pausedClockDoesNotAdvance() {
        clock.advance(1.0);
        clock.pause();
        clock.advance(3.0);
        assertEquals(10.0, clock.getDays(), TOLERANCE);
        assertTrue(clock.isPaused());
    }

    @Test
    void resumedClockAdvancesAgain() {
        clock.pause();
        clock.resume();
        clock.advance(1.0);
        assertEquals(10.0, clock.getDays(), TOLERANCE);
    }

    @Test
    void togglePauseAlternatesState() {
        clock.togglePause();
        assertTrue(clock.isPaused());
        clock.togglePause();
        assertFalse(clock.isPaused());
    }

    @Test
    void speedUpDoublesAndSlowDownHalves() {
        clock.speedUp();
        assertEquals(20.0, clock.getDaysPerSecond(), TOLERANCE);
        clock.slowDown();
        clock.slowDown();
        assertEquals(5.0, clock.getDaysPerSecond(), TOLERANCE);
    }

    @Test
    void speedIsClampedToUpperLimit() {
        for (int i = 0; i < 20; i++) {
            clock.speedUp();
        }
        assertEquals(SimulationClock.MAX_DAYS_PER_SECOND, clock.getDaysPerSecond(), TOLERANCE);
    }

    @Test
    void speedIsClampedToLowerLimit() {
        for (int i = 0; i < 20; i++) {
            clock.slowDown();
        }
        assertEquals(SimulationClock.MIN_DAYS_PER_SECOND, clock.getDaysPerSecond(), TOLERANCE);
    }

    @Test
    void changingSpeedOnlyAffectsFutureTime() {
        clock.advance(1.0);
        clock.speedUp();
        clock.advance(1.0);
        assertEquals(30.0, clock.getDays(), TOLERANCE);
    }

    @Test
    void resetRestoresInitialState() {
        clock.speedUp();
        clock.advance(2.0);
        clock.pause();
        clock.reset();
        assertEquals(0.0, clock.getDays());
        assertEquals(SimulationClock.DEFAULT_DAYS_PER_SECOND, clock.getDaysPerSecond());
        assertFalse(clock.isPaused());
    }

    @Test
    void advanceRejectsInvalidDelta() {
        assertThrows(IllegalArgumentException.class, () -> clock.advance(-0.1));
        assertThrows(IllegalArgumentException.class, () -> clock.advance(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> clock.advance(Double.POSITIVE_INFINITY));
    }
}
