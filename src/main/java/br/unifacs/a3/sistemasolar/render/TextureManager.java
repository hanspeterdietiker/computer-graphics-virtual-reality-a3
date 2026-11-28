package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.PlanetaryRings;
import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GLException;
import com.jogamp.opengl.fixedfunc.GLMatrixFunc;
import com.jogamp.opengl.util.texture.Texture;
import com.jogamp.opengl.util.texture.TextureCoords;
import com.jogamp.opengl.util.texture.TextureIO;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class TextureManager {

    static final String RESOURCE_FOLDER = "/texturas/";

    private final Map<String, Texture> textures = new HashMap<>();

    public void load(GL2 gl, CelestialBody root) {
        for (String name : textureNames(root)) {
            loadTexture(gl, name);
        }
    }

    public void load(GL2 gl, String name) {
        loadTexture(gl, name);
    }

    public Optional<Texture> textureNamed(String name) {
        return Optional.ofNullable(textures.get(name));
    }

    public Optional<Texture> textureFor(CelestialBody body) {
        return textureNamed(body.getTexture());
    }

    public static void bindNorthUp(GL2 gl, Texture texture) {
        texture.bind(gl);
        TextureCoords coords = texture.getImageTexCoords();
        gl.glMatrixMode(GL.GL_TEXTURE);
        gl.glLoadIdentity();
        gl.glTranslatef(0f, coords.top(), 0f);
        gl.glScalef(1f, coords.bottom() - coords.top(), 1f);
        gl.glMatrixMode(GLMatrixFunc.GL_MODELVIEW);
    }

    public static void resetTextureMatrix(GL2 gl) {
        gl.glMatrixMode(GL.GL_TEXTURE);
        gl.glLoadIdentity();
        gl.glMatrixMode(GLMatrixFunc.GL_MODELVIEW);
    }

    public Optional<Texture> textureFor(PlanetaryRings rings) {
        return textureNamed(rings.texture());
    }

    public int loadedCount() {
        return textures.size();
    }

    public void dispose(GL2 gl) {
        textures.values().forEach(texture -> texture.destroy(gl));
        textures.clear();
    }

    static Set<String> textureNames(CelestialBody root) {
        Set<String> names = new LinkedHashSet<>();
        collectTextureNames(root, names);
        return names;
    }

    static Optional<URL> resourceFor(String name) {
        if (name.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(TextureManager.class.getResource(RESOURCE_FOLDER + name));
    }

    private static void collectTextureNames(CelestialBody body, Set<String> names) {
        if (!body.getTexture().isBlank()) {
            names.add(body.getTexture());
        }
        body.getRings().ifPresent(rings -> names.add(rings.texture()));
        body.getSatellites().forEach(satellite -> collectTextureNames(satellite, names));
    }

    private void loadTexture(GL2 gl, String name) {
        Optional<URL> resource = resourceFor(name);
        if (resource.isEmpty()) {
            warnFallback(name, "arquivo não encontrado em " + RESOURCE_FOLDER);
            return;
        }
        try (InputStream stream = resource.get().openStream()) {
            Texture texture = TextureIO.newTexture(stream, true, fileSuffix(name));
            configureSampling(gl, texture);
            textures.put(name, texture);
        } catch (IOException | GLException e) {
            warnFallback(name, e.getMessage());
        }
    }

    private static void configureSampling(GL2 gl, Texture texture) {
        texture.setTexParameteri(gl, GL.GL_TEXTURE_MIN_FILTER, GL.GL_LINEAR_MIPMAP_LINEAR);
        texture.setTexParameteri(gl, GL.GL_TEXTURE_MAG_FILTER, GL.GL_LINEAR);
        texture.setTexParameteri(gl, GL.GL_TEXTURE_WRAP_S, GL.GL_REPEAT);
        texture.setTexParameteri(gl, GL.GL_TEXTURE_WRAP_T, GL.GL_CLAMP_TO_EDGE);
    }

    private static String fileSuffix(String name) {
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private static void warnFallback(String name, String reason) {
        System.err.println("Aviso: textura '" + name + "' não carregada (" + reason + "); usando a cor fallback.");
    }
}
