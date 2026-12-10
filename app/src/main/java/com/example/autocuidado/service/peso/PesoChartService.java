package com.example.autocuidado.service.peso;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.IdadeGestacional;
import com.example.autocuidado.model.RegistroPeso;
import com.github.mikephil.charting.data.Entry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;

public final class PesoChartService {
    private static final PesoService CALCULOS = new PesoServiceImpl();

    private PesoChartService() {}

    public static List<Entry> gerarPontos(Gestante gestante, List<RegistroPeso> registros) {
        return gerarPontos(gestante, registros, RegistroPeso::getPesoKg);
    }

    public static List<Entry> gerarPontosImc(Gestante gestante, List<RegistroPeso> registros) {
        return gerarPontos(gestante, registros, registro -> CALCULOS.calcularIMC(gestante, registro));
    }

    private static List<Entry> gerarPontos(Gestante gestante, List<RegistroPeso> registros,
                                          ToDoubleFunction<RegistroPeso> valor) {
        List<Entry> pontos = new ArrayList<>();
        for (RegistroPeso registro : registros) {
            if (CALCULOS.validarDataRegistro(gestante, registro.getData())) {
                IdadeGestacional idade = CALCULOS.calcularIdadeGestacional(gestante, registro);
                pontos.add(new Entry((float) idade.semanasFracionarias(),
                        (float) valor.applyAsDouble(registro), idade));
            }
        }
        pontos.sort(Comparator.comparingDouble(Entry::getX));
        return pontos;
    }
}
