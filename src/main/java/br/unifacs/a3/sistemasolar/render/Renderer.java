package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.camera.Camera;
import br.unifacs.a3.sistemasolar.modelo.CelestialBody;
import br.unifacs.a3.sistemasolar.modelo.PlanetaryRings;
import br.unifacs.a3.sistemasolar.modelo.Rgb;
import com.jogamp.opengl.DebugGL2;
import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.GL2GL3;
import com.jogamp.opengl.GLAutoDrawable;
import com.jogamp.opengl.GLEventListener;
import com.jogamp.opengl.fixedfunc.GLMatrixFunc;
import com.jogamp.opengl.util.texture.Texture;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Renderer implements GLEventListener {

    static final double MAX_DELTA_SECONDS = 0.25;

    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    static final int SWAP_INTERVAL_WITHOUT_VSYNC = 0;

    private final Scene scene;
    private final RenderSettings settings;
    private final FrameController frameController;
    private final SphereMesh sphere = new SphereMesh();
    private final StarrySky starrySky = new StarrySky(sphere);
    private final OrbitRing orbitRing = new OrbitRing();
    private final TextureManager textures = new TextureManager();
    private final Map<PlanetaryRings, RingMesh> ringMeshes = new HashMap<>();
    private final Hud hud = new Hud();
    private final FpsCounter fpsCounter = new FpsCounter();

    private boolean hasPreviousFrame;
    private long previousFrameNanos;
    private double lastDeltaSeconds;
    private double aspectRatio = 1.0;

    public Renderer() {
        this(false);
    }

    public Renderer(boolean wireframe) {
        this(Scene.solarSystem(), new RenderSettings(wireframe, false));
    }

    private Renderer(Scene scene, RenderSettings settings) {
        this(scene, settings, scene.clock()::advance);
    }

    public Renderer(Scene scene, RenderSettings settings, FrameController frameController) {
        this.scene = Objects.requireNonNull(scene, "scene");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.frameController = Objects.requireNonNull(frameController, "frameController");
    }

    @Override
    public void init(GLAutoDrawable drawable) {
        if (settings.debugGl()) {
            drawable.setGL(new DebugGL2(drawable.getGL().getGL2()));
        }
        GL2 gl = drawable.getGL().getGL2();

        System.out.println("OpenGL " + gl.glGetString(GL.GL_VERSION)
                + " | " + gl.glGetString(GL.GL_RENDERER)
                + " | " + gl.glGetString(GL.GL_VENDOR)
                + (settings.debugGl() ? " | DebugGL2 ativo" : ""));

        configureFixedPipeline(gl);
        loadResources(gl);
        hasPreviousFrame = false;
    }

    private void configureFixedPipeline(GL2 gl) {
        gl.glClearColor(0f, 0f, 0f, 1f);

        gl.glEnable(GL.GL_DEPTH_TEST);
        gl.glDepthFunc(GL.GL_LEQUAL);

        gl.glEnable(GL.GL_CULL_FACE);
        gl.glCullFace(GL.GL_BACK);
        gl.glFrontFace(GL.GL_CCW);

        gl.glPolygonMode(GL.GL_FRONT_AND_BACK, settings.wireframe() ? GL2GL3.GL_LINE : GL2GL3.GL_FILL);
        gl.glTexEnvi(GL2.GL_TEXTURE_ENV, GL2.GL_TEXTURE_ENV_MODE, GL2.GL_MODULATE);
        Lighting.configure(gl);

        gl.setSwapInterval(SWAP_INTERVAL_WITHOUT_VSYNC);
    }

    private void loadResources(GL2 gl) {
        sphere.upload(gl);
        System.out.println("Malha esférica: " + sphere.data().vertexCount() + " vértices, "
                + sphere.data().triangleCount() + " triângulos" + (settings.wireframe() ? " (wireframe)" : ""));

        textures.load(gl, scene.sun());
        textures.load(gl, StarrySky.TEXTURE);
        System.out.println("Texturas carregadas: " + textures.loadedCount());
        hud.init();
    }

    @Override
    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height) {
        GL2 gl = drawable.getGL().getGL2();
        gl.glViewport(0, 0, width, Math.max(height, 1));
        aspectRatio = computeAspectRatio(width, height);
    }

    @Override
    public void display(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();

        lastDeltaSeconds = computeDeltaSeconds(System.nanoTime());
        frameController.update(lastDeltaSeconds);
        fpsCounter.frame(lastDeltaSeconds);

        gl.glClear(GL.GL_COLOR_BUFFER_BIT | GL.GL_DEPTH_BUFFER_BIT);
        loadCameraMatrices(gl);
        Lighting.placeSunLight(gl);

        drawScene(gl, scene.clock().getDays());
        TextureManager.resetTextureMatrix(gl);
        drawHud(drawable);
        reportGlErrors(gl);
    }

    private void drawScene(GL2 gl, double days) {
        if (!settings.wireframe()) {
            starrySky.draw(gl, scene.camera().eye(), textures.textureNamed(StarrySky.TEXTURE));
        }
        drawBody(gl, scene.sun(), days);
        drawTranslucentOverlays(gl, scene.sun(), days);
    }

    @Override
    public void dispose(GLAutoDrawable drawable) {
        GL2 gl = drawable.getGL().getGL2();
        sphere.dispose(gl);
        textures.dispose(gl);
        hud.dispose();
        System.out.println("Contexto OpenGL encerrado; recursos liberados.");
    }

    public double getLastDeltaSeconds() {
        return lastDeltaSeconds;
    }

    public double getAspectRatio() {
        return aspectRatio;
    }

    public boolean isWireframe() {
        return settings.wireframe();
    }

    double computeDeltaSeconds(long nowNanos) {
        if (!hasPreviousFrame) {
            hasPreviousFrame = true;
            previousFrameNanos = nowNanos;
            return 0.0;
        }
        double delta = (nowNanos - previousFrameNanos) / NANOS_PER_SECOND;
        previousFrameNanos = nowNanos;
        return Math.min(Math.max(delta, 0.0), MAX_DELTA_SECONDS);
    }

    static double computeAspectRatio(int width, int height) {
        return (double) Math.max(width, 1) / Math.max(height, 1);
    }

    private void loadCameraMatrices(GL2 gl) {
        Camera camera = scene.camera();
        gl.glMatrixMode(GLMatrixFunc.GL_PROJECTION);
        gl.glLoadMatrixf(camera.projection(aspectRatio).toArray(), 0);
        gl.glMatrixMode(GLMatrixFunc.GL_MODELVIEW);
        gl.glLoadMatrixf(camera.view().toArray(), 0);
    }

    private void drawBody(GL2 gl, CelestialBody body, double days) {
        gl.glPushMatrix();
        gl.glMultMatrixf(CelestialTransforms.orbit(body, days).toArray(), 0);

        drawSphere(gl, body, days);
        for (CelestialBody satellite : body.getSatellites()) {
            drawBody(gl, satellite, days);
        }

        gl.glPopMatrix();
    }

    private void drawHud(GLAutoDrawable drawable) {
        hud.draw(drawable.getSurfaceWidth(), drawable.getSurfaceHeight(),
                hudStatus().lines(), HudHelp.lines(scene.viewOptions().isHelpVisible()));
    }

    HudStatus hudStatus() {
        String focus = frameController.focusedBody().map(CelestialBody::getName).orElse(HudStatus.FREE_CAMERA);
        return new HudStatus(fpsCounter.framesPerSecond(), scene.clock().getDays(),
                scene.clock().getDaysPerSecond(), scene.clock().isPaused(), focus);
    }

    private void drawTranslucentOverlays(GL2 gl, CelestialBody parent, double days) {
        for (CelestialBody body : parent.getSatellites()) {
            if (scene.viewOptions().areOrbitsVisible()) {
                orbitRing.draw(gl, body.getOrbitalDistance());
            }
            gl.glPushMatrix();
            gl.glMultMatrixf(CelestialTransforms.orbit(body, days).toArray(), 0);
            body.getRings().ifPresent(rings -> drawRings(gl, body, rings));
            drawTranslucentOverlays(gl, body, days);
            gl.glPopMatrix();
        }
    }

    private void drawRings(GL2 gl, CelestialBody body, PlanetaryRings rings) {
        gl.glPushMatrix();
        gl.glMultMatrixf(CelestialTransforms.ringFrame(body).toArray(), 0);
        ringMeshes.computeIfAbsent(rings, RingMesh::new).draw(gl, textures.textureFor(rings));
        gl.glPopMatrix();
    }

    private void drawSphere(GL2 gl, CelestialBody body, double days) {
        gl.glPushMatrix();
        gl.glMultMatrixf(CelestialTransforms.local(body, days).toArray(), 0);
        Lighting.setEnabled(gl, isLitByTheSun(body));
        applySurface(gl, body);
        sphere.draw(gl);
        gl.glPopMatrix();
    }

    private void applySurface(GL2 gl, CelestialBody body) {
        Optional<Texture> texture = textures.textureFor(body);
        if (texture.isPresent()) {
            gl.glEnable(GL.GL_TEXTURE_2D);
            TextureManager.bindNorthUp(gl, texture.get());
            gl.glColor3f(1f, 1f, 1f);
        } else {
            gl.glDisable(GL.GL_TEXTURE_2D);
            Rgb color = body.getFallbackColor();
            gl.glColor3f(color.red(), color.green(), color.blue());
        }
    }

    boolean isLitByTheSun(CelestialBody body) {
        return scene.viewOptions().isLightingEnabled() && body != scene.sun();
    }

    private static void reportGlErrors(GL2 gl) {
        for (int error = gl.glGetError(); error != GL.GL_NO_ERROR; error = gl.glGetError()) {
            System.err.println("Erro OpenGL: 0x" + Integer.toHexString(error));
        }
    }
}
