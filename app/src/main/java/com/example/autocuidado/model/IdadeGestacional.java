package com.example.autocuidado.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class IdadeGestacional {
    private static final int DIAS_POR_SEMANA = 7;

    private final long diasTotais;

    private IdadeGestacional(long diasTotais) {
        this.diasTotais = diasTotais;
    }

    public static IdadeGestacional entre(LocalDate dum, LocalDate data) {
        return new IdadeGestacional(ChronoUnit.DAYS.between(dum, data));
    }

    public long diasTotais() {
        return diasTotais;
    }

    public int semanasCompletas() {
        return (int) (diasTotais / DIAS_POR_SEMANA);
    }

    public int diasRestantes() {
        return (int) (diasTotais % DIAS_POR_SEMANA);
    }

    public double semanasFracionarias() {
        return (double) diasTotais / DIAS_POR_SEMANA;
    }
}
