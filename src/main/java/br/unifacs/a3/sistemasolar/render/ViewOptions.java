package br.unifacs.a3.sistemasolar.render;

public final class ViewOptions {

    private boolean lightingEnabled = true;
    private boolean orbitsVisible = true;
    private boolean helpVisible = true;

    public boolean isLightingEnabled() {
        return lightingEnabled;
    }

    public void toggleLighting() {
        lightingEnabled = !lightingEnabled;
    }

    public boolean areOrbitsVisible() {
        return orbitsVisible;
    }

    public void toggleOrbits() {
        orbitsVisible = !orbitsVisible;
    }

    public boolean isHelpVisible() {
        return helpVisible;
    }

    public void toggleHelp() {
        helpVisible = !helpVisible;
    }
}
