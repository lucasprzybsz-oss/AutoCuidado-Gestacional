package com.example.autocuidado.service;
import com.github.mikephil.charting.data.Entry;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;

import java.util.List;

public final class PesoChartService {


    private static float getX(
            Gestante gestante,
            RegistroPeso registro
    ) {
        // Calcular semana gestacional
        return 0f;
    }

    private static float getY(
            Gestante gestante,
            RegistroPeso registro
    ) {
        // Calcular ganho de peso acumulado
        return 0f;
    }

    public static List<Entry> gerarPontos(
            Gestante gestante,
            List<RegistroPeso> registros
    ) {
        // Processar e ordenar os pontos
        return null;
    }
}



