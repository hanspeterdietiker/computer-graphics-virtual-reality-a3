package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.math.Mat4;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;

public final class CelestialTransforms {

    public static final double ROTATION_VISUAL_FACTOR = 0.05;

    private CelestialTransforms() {
    }

    public static Mat4 orbit(CelestialBody body, double days) {
        return Mat4.rotateY(body.orbitalAngle(days))
                .multiply(Mat4.translate(body.getOrbitalDistance(), 0f, 0f));
    }

    public static Mat4 local(CelestialBody body, double days) {
        return Mat4.rotateZ(body.getAxialTiltDegrees())
                .multiply(Mat4.rotateY(body.rotationAngle(days * ROTATION_VISUAL_FACTOR)))
                .multiply(Mat4.scale(body.getRadius()));
    }
}
