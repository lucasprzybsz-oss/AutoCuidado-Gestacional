package com.example.autocuidado.service;

import com.example.autocuidado.interfaces.PesoService;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.github.mikephil.charting.data.Entry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PesoChartService {
    private PesoChartService() {}

    public static List<Entry> gerarPontos(Gestante gestante, List<RegistroPeso> registros) {
        PesoService calculos = new PesoServiceImpl();
        List<Entry> pontos = new ArrayList<>();
        for (RegistroPeso registro : registros) {
            if (!registro.getData().isBefore(gestante.getDataUltimaMenstruacao())) {
                float semana = (float) calculos.converter_data_semana(gestante, registro);
                pontos.add(new Entry(semana, (float) registro.getPesoKg()));
            }
        }
        pontos.sort(Comparator.comparingDouble(Entry::getX));
        return pontos;
    }
}
