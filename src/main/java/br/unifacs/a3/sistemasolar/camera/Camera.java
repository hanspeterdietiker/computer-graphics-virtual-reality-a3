package br.unifacs.a3.sistemasolar.camera;

import br.unifacs.a3.sistemasolar.math.Mat4;
import br.unifacs.a3.sistemasolar.math.Vec3;
import java.util.Objects;

public final class Camera {

    public static final double FOV_Y_DEGREES = 45.0;
    public static final double NEAR = 0.1;
    public static final double FAR = 1000.0;

    public static final float MIN_PITCH_DEGREES = -89f;
    public static final float MAX_PITCH_DEGREES = 89f;
    public static final float MIN_DISTANCE = 3f;
    public static final float MAX_DISTANCE = 400f;
    public static final double ZOOM_STEP_FACTOR = 1.1;

    public static final float INITIAL_YAW_DEGREES = 0f;
    public static final float INITIAL_PITCH_DEGREES = 25f;
    public static final float INITIAL_DISTANCE = 140f;

    private Vec3 target;
    private float yawDegrees;
    private float pitchDegrees;
    private float distance;

    public Camera() {
        reset();
    }

    public void reset() {
        target = Vec3.ZERO;
        yawDegrees = INITIAL_YAW_DEGREES;
        pitchDegrees = INITIAL_PITCH_DEGREES;
        distance = INITIAL_DISTANCE;
    }

    public Mat4 projection(double aspectRatio) {
        return Mat4.perspective(FOV_Y_DEGREES, aspectRatio, NEAR, FAR);
    }

    public Mat4 view() {
        return Mat4.lookAt(eye(), target, Vec3.UNIT_Y);
    }

    public Vec3 eye() {
        double yaw = Math.toRadians(yawDegrees);
        double pitch = Math.toRadians(pitchDegrees);
        Vec3 offset = new Vec3(
                (float) (Math.cos(pitch) * Math.sin(yaw)),
                (float) Math.sin(pitch),
                (float) (Math.cos(pitch) * Math.cos(yaw)));
        return target.add(offset.scale(distance));
    }

    public Vec3 screenRight() {
        return viewDirection().cross(Vec3.UNIT_Y).normalize();
    }

    public Vec3 screenUp() {
        return screenRight().cross(viewDirection());
    }

    public void orbit(float deltaYawDegrees, float deltaPitchDegrees) {
        setYawDegrees(yawDegrees + deltaYawDegrees);
        setPitchDegrees(pitchDegrees + deltaPitchDegrees);
    }

    public void zoom(double steps) {
        double zoomed = distance * Math.pow(ZOOM_STEP_FACTOR, steps);
        setDistance((float) Math.min(zoomed, MAX_DISTANCE));
    }

    public void pan(float right, float up) {
        setTarget(target.add(screenRight().scale(right)).add(screenUp().scale(up)));
    }

    private Vec3 viewDirection() {
        return target.subtract(eye()).normalize();
    }

    public Vec3 getTarget() {
        return target;
    }

    public void setTarget(Vec3 target) {
        this.target = Objects.requireNonNull(target, "target");
    }

    public float getYawDegrees() {
        return yawDegrees;
    }

    public void setYawDegrees(float yawDegrees) {
        this.yawDegrees = (float) normalizeYaw(yawDegrees);
    }

    public float getPitchDegrees() {
        return pitchDegrees;
    }

    public void setPitchDegrees(float pitchDegrees) {
        this.pitchDegrees = clamp(pitchDegrees, MIN_PITCH_DEGREES, MAX_PITCH_DEGREES);
    }

    public float getDistance() {
        return distance;
    }

    public void setDistance(float distance) {
        this.distance = clamp(distance, MIN_DISTANCE, MAX_DISTANCE);
    }

    private static double normalizeYaw(float degrees) {
        double normalized = requireFinite(degrees) % 360.0;
        double positive = normalized < 0.0 ? normalized + 360.0 : normalized;
        return (float) positive >= 360f ? 0.0 : positive;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, requireFinite(value)));
    }

    private static float requireFinite(float value) {
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException("Valor da câmera deve ser finito: " + value);
        }
        return value;
    }
}
