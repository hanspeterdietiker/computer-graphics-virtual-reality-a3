package br.unifacs.a3.sistemasolar.render;

import java.util.List;

public final class HudHelp {

    static final List<String> CONTROLS = List.of(
            "Arrastar (esquerdo): girar  |  Arrastar (direito): mover  |  Roda: zoom",
            "0-8: focar no Sol/planeta  |  Espaço: pausar  |  + / -: velocidade",
            "O: órbitas  |  L: iluminação  |  R: resetar  |  H: ocultar ajuda  |  Esc: sair");
    static final List<String> HIDDEN = List.of("H: mostrar ajuda");

    private HudHelp() {
    }

    public static List<String> lines(boolean visible) {
        return visible ? CONTROLS : HIDDEN;
    }
}
