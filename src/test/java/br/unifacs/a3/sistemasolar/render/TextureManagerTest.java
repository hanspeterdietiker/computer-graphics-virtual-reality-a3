package br.unifacs.a3.sistemasolar.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.SolarSystemCatalog;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class TextureManagerTest {

    private static final long MAX_TOTAL_BYTES = 20L * 1024 * 1024;

    private final CelestialBody sun = SolarSystemCatalog.createSun();

    @Test
    void collectsBodyAndRingTexturesInTheTree() {
        Set<String> names = TextureManager.textureNames(sun);
        assertEquals(11, names.size());
        assertTrue(names.contains("saturno_anel.png"));
        assertTrue(names.contains("sol.jpg"));
        assertTrue(names.contains("lua.jpg"));
    }

    @Test
    void everyCatalogTextureIsOnTheClasspath() {
        for (String name : TextureManager.textureNames(sun)) {
            assertTrue(TextureManager.resourceFor(name).isPresent(), "textura ausente: " + name);
        }
    }

    @Test
    void texturesAreEquirectangular2k() throws IOException {
        for (String name : bodyTextureNames()) {
            BufferedImage image = read(TextureManager.resourceFor(name).orElseThrow());
            assertEquals(2048, image.getWidth(), name);
            assertEquals(1024, image.getHeight(), name);
        }
    }

    @Test
    void texturesKeepRepositoryLight() throws IOException {
        long total = 0;
        for (String name : TextureManager.textureNames(sun)) {
            try (InputStream stream = TextureManager.resourceFor(name).orElseThrow().openStream()) {
                total += stream.readAllBytes().length;
            }
        }
        assertTrue(total < MAX_TOTAL_BYTES, "texturas somam " + total + " bytes");
    }

    @Test
    void missingOrBlankTextureHasNoResource() {
        assertTrue(TextureManager.resourceFor("nao-existe.jpg").isEmpty());
        assertTrue(TextureManager.resourceFor("").isEmpty());
    }

    @Test
    void bodyWithoutLoadedTextureFallsBackToColor() {
        TextureManager textures = new TextureManager();
        assertTrue(textures.textureFor(sun).isEmpty());
        assertEquals(0, textures.loadedCount());
    }

    @Test
    void bodiesWithoutTextureAreSkipped() {
        CelestialBody plain = CelestialBody.builder("Sem textura").build();
        assertTrue(TextureManager.textureNames(plain).isEmpty());
    }

    @Test
    void ringTextureHasAlphaChannel() throws IOException {
        BufferedImage ring = read(TextureManager.resourceFor("saturno_anel.png").orElseThrow());
        assertTrue(ring.getColorModel().hasAlpha());
        assertTrue(ring.getWidth() > ring.getHeight());
    }

    private List<String> bodyTextureNames() {
        return TextureManager.textureNames(sun).stream().filter(name -> name.endsWith(".jpg")).toList();
    }

    private static BufferedImage read(URL resource) throws IOException {
        try (InputStream stream = resource.openStream()) {
            return ImageIO.read(stream);
        }
    }
}
