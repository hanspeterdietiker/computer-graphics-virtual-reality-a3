package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.math.Vec3;
import org.junit.jupiter.api.Test;

class OrbitRingTest {

    private static final float TOLERANCE = 1e-6f;

    @Test
    void ringHas128SegmentsByDefault() {
        assertEquals(128, OrbitRing.SEGMENTS);
        assertEquals(128 * 3, OrbitRing.unitCircle(OrbitRing.SEGMENTS).length);
    }

    @Test
    void everyPointLiesOnUnitCircleInOrbitalPlane() {
        float[] points = OrbitRing.unitCircle(OrbitRing.SEGMENTS);
        for (int i = 0; i < OrbitRing.SEGMENTS; i++) {
            Vec3 p = point(points, i);
            assertEquals(1f, p.length(), TOLERANCE, "ponto " + i);
            assertEquals(0f, p.y(), "ponto " + i);
        }
    }

    @Test
    void ringStartsWhereBodiesStartAndFollowsOrbitDirection() {
        float[] points = OrbitRing.unitCircle(4);
        assertEquals(0f, point(points, 0).subtract(Vec3.UNIT_X).length(), TOLERANCE);
        Vec3 second = point(points, 1);
        assertEquals(0f, second.x(), TOLERANCE);
        assertEquals(-1f, second.z(), TOLERANCE);
    }

    @Test
    void segmentsAreEvenlySpaced() {
        float[] points = OrbitRing.unitCircle(OrbitRing.SEGMENTS);
        float expected = point(points, 0).subtract(point(points, 1)).length();
        for (int i = 1; i < OrbitRing.SEGMENTS; i++) {
            Vec3 next = point(points, (i + 1) % OrbitRing.SEGMENTS);
            assertEquals(expected, point(points, i).subtract(next).length(), 1e-5f, "segmento " + i);
        }
    }

    @Test
    void colorIsTranslucentGray() {
        float[] color = OrbitRing.COLOR;
        assertEquals(color[0], color[1]);
        assertEquals(color[1], color[2]);
        assertTrue(color[3] > 0f && color[3] < 1f);
    }

    @Test
    void rejectsDegenerateRing() {
        assertThrows(IllegalArgumentException.class, () -> OrbitRing.unitCircle(2));
    }

    @Test
    void orbitsStartVisibleAndToggle() {
        ViewOptions options = new ViewOptions();
        assertTrue(options.areOrbitsVisible());
        options.toggleOrbits();
        assertFalse(options.areOrbitsVisible());
    }

    private static Vec3 point(float[] points, int index) {
        return new Vec3(points[3 * index], points[3 * index + 1], points[3 * index + 2]);
    }
}
