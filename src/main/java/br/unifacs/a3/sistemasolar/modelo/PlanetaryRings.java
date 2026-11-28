package br.unifacs.a3.sistemasolar.modelo;

import java.util.Objects;

public record PlanetaryRings(float innerRadiusFactor, float outerRadiusFactor, String texture) {

    public PlanetaryRings {
        if (!(innerRadiusFactor > 0f && innerRadiusFactor < outerRadiusFactor && Float.isFinite(outerRadiusFactor))) {
            throw new IllegalArgumentException("Exige 0 < raio interno < raio externo: "
                    + innerRadiusFactor + ", " + outerRadiusFactor);
        }
        Objects.requireNonNull(texture, "texture");
    }
}
