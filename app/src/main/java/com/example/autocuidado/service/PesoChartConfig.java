package com.example.autocuidado.service;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;

public final class PesoChartConfig {
    private PesoChartConfig() {}

    public static void configurar(LineChart grafico, String semRegistros, String descricaoEixos) {
        grafico.setNoDataText(semRegistros);
        grafico.getDescription().setEnabled(false);
        grafico.setContentDescription(descricaoEixos);
        grafico.getAxisRight().setEnabled(false);
        grafico.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        grafico.getXAxis().setAxisMinimum(0f);
        grafico.getXAxis().setGranularity(1f);
    }
}
