package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.math.Mat4;
import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import java.util.List;

public final class CelestialTransforms {

    public static final double ROTATION_VISUAL_FACTOR = 0.05;

    private CelestialTransforms() {
    }

    public static Mat4 orbit(CelestialBody body, double days) {
        return Mat4.rotateY(body.orbitalAngle(days))
                .multiply(Mat4.translate(body.getOrbitalDistance(), 0f, 0f));
    }

    public static Vec3 worldPosition(List<CelestialBody> pathFromRoot, double days) {
        Mat4 frame = Mat4.identity();
        for (CelestialBody body : pathFromRoot) {
            frame = frame.multiply(orbit(body, days));
        }
        return frame.transformPoint(Vec3.ZERO);
    }

    public static Mat4 ringFrame(CelestialBody body) {
        return Mat4.rotateZ(body.getAxialTiltDegrees()).multiply(Mat4.scale(body.getRadius()));
    }

    public static Mat4 local(CelestialBody body, double days) {
        return Mat4.rotateZ(body.getAxialTiltDegrees())
                .multiply(Mat4.rotateY(body.rotationAngle(days * ROTATION_VISUAL_FACTOR)))
                .multiply(Mat4.scale(body.getRadius()));
    }
}
