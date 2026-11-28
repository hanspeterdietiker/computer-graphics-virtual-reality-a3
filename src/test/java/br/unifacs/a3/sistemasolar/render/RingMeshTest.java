package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.math.Vec3;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.PlanetaryRings;
import br.unifacs.a3.sistemasolar.modelo.SolarSystemCatalog;
import java.util.List;
import org.junit.jupiter.api.Test;

class RingMeshTest {

    private static final float TOLERANCE = 1e-5f;

    private final CelestialBody sun = SolarSystemCatalog.createSun();
    private final CelestialBody saturn = sun.getSatellites().get(5);

    @Test
    void onlySaturnHasRingsFromScope() {
        PlanetaryRings rings = saturn.getRings().orElseThrow();
        assertEquals("Saturno", saturn.getName());
        assertEquals(1.2f, rings.innerRadiusFactor());
        assertEquals(2.3f, rings.outerRadiusFactor());
        assertEquals("saturno_anel.png", rings.texture());
        List<String> ringed = sun.getSatellites().stream()
                .filter(planet -> planet.getRings().isPresent())
                .map(CelestialBody::getName)
                .toList();
        assertEquals(List.of("Saturno"), ringed);
    }

    @Test
    void stripAlternatesInnerAndOuterEdgesInOrbitalPlane() {
        float[] points = RingMesh.positions(64, 1.2f, 2.3f);
        assertEquals(65 * 2 * 3, points.length);
        for (int i = 0; i < points.length / 3; i++) {
            Vec3 p = point(points, i);
            float expectedRadius = i % 2 == 0 ? 1.2f : 2.3f;
            assertEquals(expectedRadius, p.length(), TOLERANCE, "vértice " + i);
            assertEquals(0f, p.y(), "vértice " + i);
        }
    }

    @Test
    void stripClosesTheLoop() {
        int segments = 32;
        float[] points = RingMesh.positions(segments, 1.2f, 2.3f);
        Vec3 firstInner = point(points, 0);
        Vec3 lastInner = point(points, 2 * segments);
        assertEquals(0f, firstInner.subtract(lastInner).length(), TOLERANCE);
    }

    @Test
    void textureRunsFromInnerToOuterEdge() {
        float[] uv = RingMesh.texCoords(8);
        assertEquals(9 * 2 * 2, uv.length);
        for (int vertex = 0; vertex < uv.length / 2; vertex++) {
            float expectedU = vertex % 2 == 0 ? 0f : 1f;
            assertEquals(expectedU, uv[2 * vertex], "u do vértice " + vertex);
            assertEquals(RingMesh.TEXTURE_ROW, uv[2 * vertex + 1], "v do vértice " + vertex);
        }
    }

    @Test
    void ringPlaneSharesSaturnTiltButNotItsSpin() {
        Vec3 ringNormal = CelestialTransforms.ringFrame(saturn).transformDirection(Vec3.UNIT_Y).normalize();
        Vec3 spinAxis = CelestialTransforms.local(saturn, 123).transformDirection(Vec3.UNIT_Y).normalize();
        assertEquals(0f, ringNormal.subtract(spinAxis).length(), TOLERANCE);
        assertEquals(26.73, Math.toDegrees(Math.acos(ringNormal.dot(Vec3.UNIT_Y))), 1e-3);
    }

    @Test
    void ringFrameScalesByPlanetRadius() {
        Vec3 innerEdge = CelestialTransforms.ringFrame(saturn).transformPoint(new Vec3(1.2f, 0f, 0f));
        assertEquals(1.2f * saturn.getRadius(), innerEdge.length(), 1e-4f);
    }

    @Test
    void ringsRequireInnerSmallerThanOuter() {
        assertThrows(IllegalArgumentException.class, () -> new PlanetaryRings(2.3f, 1.2f, "a.png"));
        assertThrows(IllegalArgumentException.class, () -> new PlanetaryRings(0f, 1.2f, "a.png"));
        assertThrows(NullPointerException.class, () -> new PlanetaryRings(1.2f, 2.3f, null));
        assertTrue(CelestialBody.builder("Sem anel").build().getRings().isEmpty());
    }

    private static Vec3 point(float[] points, int index) {
        return new Vec3(points[3 * index], points[3 * index + 1], points[3 * index + 2]);
    }
}
