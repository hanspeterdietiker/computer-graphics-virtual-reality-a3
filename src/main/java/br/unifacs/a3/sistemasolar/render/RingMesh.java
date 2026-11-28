package br.unifacs.a3.sistemasolar.render;

import br.unifacs.a3.sistemasolar.modelo.PlanetaryRings;
import com.jogamp.common.nio.Buffers;
import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.fixedfunc.GLLightingFunc;
import com.jogamp.opengl.fixedfunc.GLPointerFunc;
import com.jogamp.opengl.util.texture.Texture;
import java.nio.FloatBuffer;
import java.util.Optional;

public final class RingMesh {

    public static final int SEGMENTS = 128;
    static final float TEXTURE_ROW = 0.5f;
    static final float[] UNTEXTURED_COLOR = {0.8f, 0.75f, 0.6f, 0.6f};

    private final int vertexCount;
    private final FloatBuffer positions;
    private final FloatBuffer texCoords;

    public RingMesh(PlanetaryRings rings) {
        float[] positionArray = positions(SEGMENTS, rings.innerRadiusFactor(), rings.outerRadiusFactor());
        this.vertexCount = positionArray.length / 3;
        this.positions = Buffers.newDirectFloatBuffer(positionArray);
        this.texCoords = Buffers.newDirectFloatBuffer(texCoords(SEGMENTS));
    }

    static float[] positions(int segments, float innerRadius, float outerRadius) {
        float[] points = new float[(segments + 1) * 2 * 3];
        for (int i = 0; i <= segments; i++) {
            double theta = 2.0 * Math.PI * i / segments;
            float cos = (float) Math.cos(theta);
            float sin = (float) -Math.sin(theta);
            int p = i * 6;
            points[p] = innerRadius * cos;
            points[p + 2] = innerRadius * sin;
            points[p + 3] = outerRadius * cos;
            points[p + 5] = outerRadius * sin;
        }
        return points;
    }

    static float[] texCoords(int segments) {
        float[] uv = new float[(segments + 1) * 2 * 2];
        for (int i = 0; i <= segments; i++) {
            int t = i * 4;
            uv[t] = 0f;
            uv[t + 1] = TEXTURE_ROW;
            uv[t + 2] = 1f;
            uv[t + 3] = TEXTURE_ROW;
        }
        return uv;
    }

    public void draw(GL2 gl, Optional<Texture> texture) {
        beginTranslucentDoubleSided(gl);
        applySurface(gl, texture);

        gl.glEnableClientState(GLPointerFunc.GL_VERTEX_ARRAY);
        gl.glEnableClientState(GLPointerFunc.GL_TEXTURE_COORD_ARRAY);
        gl.glVertexPointer(3, GL.GL_FLOAT, 0, positions);
        gl.glTexCoordPointer(2, GL.GL_FLOAT, 0, texCoords);
        gl.glDrawArrays(GL.GL_TRIANGLE_STRIP, 0, vertexCount);
        gl.glDisableClientState(GLPointerFunc.GL_TEXTURE_COORD_ARRAY);
        gl.glDisableClientState(GLPointerFunc.GL_VERTEX_ARRAY);

        endTranslucentDoubleSided(gl);
    }

    private static void applySurface(GL2 gl, Optional<Texture> texture) {
        if (texture.isPresent()) {
            gl.glEnable(GL.GL_TEXTURE_2D);
            TextureManager.bindNorthUp(gl, texture.get());
            gl.glColor4f(1f, 1f, 1f, 1f);
        } else {
            gl.glDisable(GL.GL_TEXTURE_2D);
            gl.glColor4fv(UNTEXTURED_COLOR, 0);
        }
    }

    private static void beginTranslucentDoubleSided(GL2 gl) {
        gl.glDisable(GLLightingFunc.GL_LIGHTING);
        gl.glDisable(GL.GL_CULL_FACE);
        gl.glEnable(GL.GL_BLEND);
        gl.glBlendFunc(GL.GL_SRC_ALPHA, GL.GL_ONE_MINUS_SRC_ALPHA);
        gl.glDepthMask(false);
    }

    private static void endTranslucentDoubleSided(GL2 gl) {
        gl.glDepthMask(true);
        gl.glDisable(GL.GL_BLEND);
        gl.glDisable(GL.GL_TEXTURE_2D);
        gl.glEnable(GL.GL_CULL_FACE);
    }
}
