package br.unifacs.a3.sistemasolar.render;

public final class FpsCounter {

    static final double SAMPLE_SECONDS = 0.5;

    private int framesInSample;
    private double secondsInSample;
    private double framesPerSecond;

    public void frame(double deltaSeconds) {
        framesInSample++;
        secondsInSample += deltaSeconds;
        if (secondsInSample >= SAMPLE_SECONDS) {
            framesPerSecond = framesInSample / secondsInSample;
            framesInSample = 0;
            secondsInSample = 0.0;
        }
    }

    public double framesPerSecond() {
        return framesPerSecond;
    }
}
