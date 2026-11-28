package br.unifacs.a3.sistemasolar.app;

import br.unifacs.a3.sistemasolar.camera.Camera;
import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.render.CelestialTransforms;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class CameraFocus {

    public static final int SUN_INDEX = 0;
    static final double TRANSITION_SECONDS = 0.5;
    static final float DISTANCE_PER_RADIUS = 8f;

    private final Camera camera;
    private final CelestialBody sun;

    private List<CelestialBody> pathFromSun = List.of();
    private Vec3 startTarget = Vec3.ZERO;
    private float startDistance;
    private double elapsedSeconds;

    public CameraFocus(Camera camera, CelestialBody sun) {
        this.camera = Objects.requireNonNull(camera, "camera");
        this.sun = Objects.requireNonNull(sun, "sun");
    }

    public void focusOn(int index) {
        pathFor(index).ifPresent(path -> {
            pathFromSun = path;
            startTarget = camera.getTarget();
            startDistance = camera.getDistance();
            elapsedSeconds = 0.0;
        });
    }

    public void release() {
        pathFromSun = List.of();
    }

    public Optional<CelestialBody> focusedBody() {
        return pathFromSun.isEmpty() ? Optional.empty() : Optional.of(pathFromSun.get(pathFromSun.size() - 1));
    }

    public void update(double days, double deltaSeconds) {
        focusedBody().ifPresent(body -> follow(body, days, deltaSeconds));
    }

    private void follow(CelestialBody body, double days, double deltaSeconds) {
        boolean wasTransitioning = elapsedSeconds < TRANSITION_SECONDS;
        elapsedSeconds = Math.min(elapsedSeconds + deltaSeconds, TRANSITION_SECONDS);
        float progress = (float) (elapsedSeconds / TRANSITION_SECONDS);

        Vec3 bodyPosition = CelestialTransforms.worldPosition(pathFromSun, days);
        camera.setTarget(startTarget.lerp(bodyPosition, progress));
        if (wasTransitioning) {
            float goalDistance = body.getRadius() * DISTANCE_PER_RADIUS;
            camera.setDistance(startDistance + (goalDistance - startDistance) * progress);
        }
    }

    private Optional<List<CelestialBody>> pathFor(int index) {
        if (index == SUN_INDEX) {
            return Optional.of(List.of(sun));
        }
        List<CelestialBody> planets = sun.getSatellites();
        if (index < 1 || index > planets.size()) {
            return Optional.empty();
        }
        return Optional.of(List.of(sun, planets.get(index - 1)));
    }
}
