package br.unifacs.a3.sistemasolar.render;

public final class ViewOptions {

    private boolean lightingEnabled = true;

    public boolean isLightingEnabled() {
        return lightingEnabled;
    }

    public void toggleLighting() {
        lightingEnabled = !lightingEnabled;
    }
}
