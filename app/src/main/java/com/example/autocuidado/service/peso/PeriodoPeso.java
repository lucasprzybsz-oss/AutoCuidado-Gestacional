package com.example.autocuidado.service.peso;

import com.example.autocuidado.model.RegistroPeso;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public enum PeriodoPeso {
    MENSAL,
    TRIMESTRAL,
    TUDO;

    /** Recorta registros já validados para a gestação, preservando a ordem e as datas originais. */
    public List<RegistroPeso> filtrar(List<RegistroPeso> registros, LocalDate hoje) {
        LocalDate inicio;
        switch (this) {
            case MENSAL:
                inicio = hoje.minusDays(29);
                break;
            case TRIMESTRAL:
                inicio = hoje.minusMonths(3);
                break;
            default:
                inicio = LocalDate.MIN;
        }
        return registros.stream()
                .filter(registro -> !registro.getData().isBefore(inicio) && !registro.getData().isAfter(hoje))
                .collect(Collectors.toList());
    }
}
