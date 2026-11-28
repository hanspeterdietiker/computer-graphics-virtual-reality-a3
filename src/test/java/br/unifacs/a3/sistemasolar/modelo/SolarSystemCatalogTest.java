package br.unifacs.a3.sistemasolar.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SolarSystemCatalogTest {

    private static final double TOLERANCE = 1e-6;

    private final CelestialBody sun = SolarSystemCatalog.createSun();

    @Test
    void sunHasEightPlanetsInOrderFromTheSun() {
        assertEquals(
                List.of("Mercúrio", "Vênus", "Terra", "Marte", "Júpiter", "Saturno", "Urano", "Netuno"),
                sun.getSatellites().stream().map(CelestialBody::getName).toList());
    }

    @Test
    void moonIsTheOnlySatelliteOfEarth() {
        CelestialBody earth = find("Terra");
        assertEquals(List.of("Lua"), earth.getSatellites().stream().map(CelestialBody::getName).toList());
    }

    @Test
    void onlyEarthHasSatellites() {
        long planetsWithSatellites = sun.getSatellites().stream()
                .filter(planet -> !planet.getSatellites().isEmpty())
                .count();
        assertEquals(1, planetsWithSatellites);
    }

    @Test
    void sunDoesNotOrbit() {
        assertEquals(0f, sun.getOrbitalDistance());
        assertEquals(0.0, sun.getOrbitalPeriodDays());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "Sol,      5.0,  0,   0,        609.1,   7.25",
            "Mercúrio, 0.40, 9,   87.97,    1407.6,  0.03",
            "Vênus,    0.90, 13,  224.70,   -5832.5, 177.4",
            "Terra,    1.00, 18,  365.26,   23.93,   23.44",
            "Lua,      0.27, 2.0, 27.32,    655.7,   6.68",
            "Marte,    0.60, 23,  686.98,   24.62,   25.19",
            "Júpiter,  2.80, 34,  4332.59,  9.93,    3.13",
            "Saturno,  2.40, 46,  10759.22, 10.66,   26.73",
            "Urano,    1.70, 57,  30688.50, -17.24,  97.77",
            "Netuno,   1.60, 67,  60182.00, 16.11,   28.32"
    })
    void bodyMatchesScopeTable(String name, float radius, float distance, double orbitalPeriodDays,
            double rotationPeriodHours, float axialTiltDegrees) {
        CelestialBody body = find(name);
        assertEquals(radius, body.getRadius(), TOLERANCE);
        assertEquals(distance, body.getOrbitalDistance(), TOLERANCE);
        assertEquals(orbitalPeriodDays, body.getOrbitalPeriodDays(), TOLERANCE);
        assertEquals(rotationPeriodHours, body.getRotationPeriodHours(), TOLERANCE);
        assertEquals(axialTiltDegrees, body.getAxialTiltDegrees(), TOLERANCE);
    }

    @Test
    void planetsAreFartherThanThePreviousOneAndOutsideTheSun() {
        float previousDistance = sun.getRadius();
        for (CelestialBody planet : sun.getSatellites()) {
            assertTrue(planet.getOrbitalDistance() > previousDistance, planet.getName());
            previousDistance = planet.getOrbitalDistance();
        }
    }

    @Test
    void everyBodyHasJpgTexture() {
        for (CelestialBody body : allBodies()) {
            assertTrue(body.getTexture().endsWith(".jpg"), body.getName() + ": " + body.getTexture());
        }
    }

    @Test
    void catalogNamesTheDataSource() {
        assertFalse(SolarSystemCatalog.DATA_SOURCE.isBlank());
        assertTrue(SolarSystemCatalog.DATA_SOURCE.contains("NASA"));
    }

    @Test
    void eachCallBuildsANewTree() {
        assertNotSame(sun, SolarSystemCatalog.createSun());
    }

    private CelestialBody find(String name) {
        return allBodies().stream()
                .filter(body -> body.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("corpo não encontrado: " + name));
    }

    private List<CelestialBody> allBodies() {
        List<CelestialBody> bodies = new ArrayList<>();
        collect(sun, bodies);
        return bodies;
    }

    private static void collect(CelestialBody body, List<CelestialBody> into) {
        into.add(body);
        body.getSatellites().forEach(child -> collect(child, into));
    }
}
