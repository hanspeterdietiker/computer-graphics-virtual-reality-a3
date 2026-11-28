package br.unifacs.a3.sistemasolar.render;

import com.jogamp.opengl.GL;
import com.jogamp.opengl.GL2;
import com.jogamp.opengl.fixedfunc.GLLightingFunc;

public final class Lighting {

    static final float AMBIENT_INTENSITY = 0.05f;
    static final float[] SUN_POSITION_HOMOGENEOUS = {0f, 0f, 0f, 1f};
    static final float[] SUN_DIFFUSE = {1f, 1f, 1f, 1f};
    static final float[] NO_LIGHT = {0f, 0f, 0f, 1f};

    private Lighting() {
    }

    public static void configure(GL2 gl) {
        gl.glLightModelfv(GL2.GL_LIGHT_MODEL_AMBIENT, sceneAmbient(), 0);
        gl.glLightfv(GLLightingFunc.GL_LIGHT0, GLLightingFunc.GL_AMBIENT, NO_LIGHT, 0);
        gl.glLightfv(GLLightingFunc.GL_LIGHT0, GLLightingFunc.GL_DIFFUSE, SUN_DIFFUSE, 0);
        gl.glLightfv(GLLightingFunc.GL_LIGHT0, GLLightingFunc.GL_SPECULAR, NO_LIGHT, 0);
        gl.glEnable(GLLightingFunc.GL_LIGHT0);

        gl.glEnable(GLLightingFunc.GL_COLOR_MATERIAL);
        gl.glColorMaterial(GL.GL_FRONT, GLLightingFunc.GL_AMBIENT_AND_DIFFUSE);
        gl.glEnable(GLLightingFunc.GL_NORMALIZE);
    }

    public static void placeSunLight(GL2 gl) {
        gl.glLightfv(GLLightingFunc.GL_LIGHT0, GLLightingFunc.GL_POSITION, SUN_POSITION_HOMOGENEOUS, 0);
    }

    public static void setEnabled(GL2 gl, boolean enabled) {
        if (enabled) {
            gl.glEnable(GLLightingFunc.GL_LIGHTING);
        } else {
            gl.glDisable(GLLightingFunc.GL_LIGHTING);
        }
    }

    static float[] sceneAmbient() {
        return new float[] {AMBIENT_INTENSITY, AMBIENT_INTENSITY, AMBIENT_INTENSITY, 1f};
    }
}
