package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.math.Mat4;
import br.unifacs.a3.sistemasolar.math.Vec3;
import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.fixedfunc.GLLightingFunc;
import com.jogamp.opengl.util.texture.Texture;
import java.util.Objects;
import java.util.Optional;

public final class StarrySky {

    public static final float RADIUS = 900f;
    public static final String TEXTURE = "estrelas.jpg";
    static final float[] UNTEXTURED_COLOR = {0.02f, 0.02f, 0.05f};

    private final SphereMesh sphere;

    public StarrySky(SphereMesh sphere) {
        this.sphere = Objects.requireNonNull(sphere, "sphere");
    }

    public static Mat4 transform(Vec3 eye) {
        return Mat4.translate(eye).multiply(Mat4.scale(-RADIUS, RADIUS, RADIUS));
    }

    public void draw(GL2 gl, Vec3 eye, Optional<Texture> texture) {
        gl.glPushMatrix();
        gl.glMultMatrixf(transform(eye).toArray(), 0);
        beginBackground(gl);
        applySurface(gl, texture);
        sphere.draw(gl);
        endBackground(gl);
        gl.glPopMatrix();
    }

    private static void applySurface(GL2 gl, Optional<Texture> texture) {
        if (texture.isPresent()) {
            gl.glEnable(GL.GL_TEXTURE_2D);
            TextureManager.bindNorthUp(gl, texture.get());
            gl.glColor3f(1f, 1f, 1f);
        } else {
            gl.glDisable(GL.GL_TEXTURE_2D);
            gl.glColor3fv(UNTEXTURED_COLOR, 0);
        }
    }

    private static void beginBackground(GL2 gl) {
        gl.glDisable(GLLightingFunc.GL_LIGHTING);
        gl.glDisable(GL.GL_CULL_FACE);
        gl.glDepthMask(false);
    }

    private static void endBackground(GL2 gl) {
        gl.glDepthMask(true);
        gl.glEnable(GL.GL_CULL_FACE);
        gl.glDisable(GL.GL_TEXTURE_2D);
    }
}
