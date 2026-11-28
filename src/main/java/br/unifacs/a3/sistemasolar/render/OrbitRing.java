package br.unifacs.a3.sistemasolar.render;

import com.jogamp.common.nio.Buffers;
import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.fixedfunc.GLLightingFunc;
import com.jogamp.opengl.fixedfunc.GLPointerFunc;
import java.nio.FloatBuffer;

public final class OrbitRing {

    public static final int SEGMENTS = 128;
    static final float[] COLOR = {0.6f, 0.6f, 0.6f, 0.35f};

    private final FloatBuffer unitCircle = Buffers.newDirectFloatBuffer(unitCircle(SEGMENTS));

    static float[] unitCircle(int segments) {
        if (segments < 3) {
            throw new IllegalArgumentException("A órbita precisa de pelo menos 3 segmentos: " + segments);
        }
        float[] points = new float[segments * 3];
        for (int i = 0; i < segments; i++) {
            double theta = 2.0 * Math.PI * i / segments;
            points[3 * i] = (float) Math.cos(theta);
            points[3 * i + 2] = (float) -Math.sin(theta);
        }
        return points;
    }

    public void draw(GL2 gl, float radius) {
        gl.glPushMatrix();
        gl.glScalef(radius, 1f, radius);
        beginTranslucentLines(gl);

        gl.glEnableClientState(GLPointerFunc.GL_VERTEX_ARRAY);
        gl.glVertexPointer(3, GL.GL_FLOAT, 0, unitCircle);
        gl.glDrawArrays(GL.GL_LINE_LOOP, 0, SEGMENTS);
        gl.glDisableClientState(GLPointerFunc.GL_VERTEX_ARRAY);

        endTranslucentLines(gl);
        gl.glPopMatrix();
    }

    private static void beginTranslucentLines(GL2 gl) {
        gl.glDisable(GLLightingFunc.GL_LIGHTING);
        gl.glDisable(GL.GL_TEXTURE_2D);
        gl.glEnable(GL.GL_BLEND);
        gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA);
        gl.glDepthMask(false);
        gl.glColor4fv(COLOR, 0);
    }

    private static void endTranslucentLines(GL2 gl) {
        gl.glDepthMask(true);
        gl.glDisable(GL.GL_BLEND);
    }
}
