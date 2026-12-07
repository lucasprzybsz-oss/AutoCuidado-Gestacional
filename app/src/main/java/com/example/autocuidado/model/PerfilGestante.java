package com.example.autocuidado.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class PerfilGestante implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Gestante gestante;
    private final List<RegistroPeso> pesos;
    private final List<Duvida> duvidas;

    public PerfilGestante(Gestante gestante, List<RegistroPeso> pesos) {
        this(gestante, pesos, Collections.emptyList());
    }

    public PerfilGestante(Gestante gestante, List<RegistroPeso> pesos, List<Duvida> duvidas) {
        this.gestante = Objects.requireNonNull(gestante);

        List<RegistroPeso> pesosOrdenados = new ArrayList<>(pesos);
        pesosOrdenados.sort(Comparator.comparing(RegistroPeso::getData));
        this.pesos = Collections.unmodifiableList(pesosOrdenados);
        this.duvidas = Collections.unmodifiableList(new ArrayList<>(duvidas));
    }

    public Gestante getGestante() {
        return gestante;
    }

    public List<RegistroPeso> getPesos() {
        return pesos;
    }

    public List<Duvida> getDuvidas() {
        return duvidas;
    }
}