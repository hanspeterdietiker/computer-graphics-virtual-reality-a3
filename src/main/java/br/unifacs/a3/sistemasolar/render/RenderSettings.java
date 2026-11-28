package br.unifacs.a3.sistemasolar.render;

import java.util.List;

public record RenderSettings(boolean wireframe, boolean debugGl) {

    public static final String WIREFRAME_FLAG = "--wireframe";
    public static final String DEBUG_GL_FLAG = "--debug-gl";
    public static final RenderSettings DEFAULT = new RenderSettings(false, false);

    public static RenderSettings fromArguments(List<String> arguments) {
        return new RenderSettings(arguments.contains(WIREFRAME_FLAG), arguments.contains(DEBUG_GL_FLAG));
    }
}
