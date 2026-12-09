package com.example.autocuidado.ui.home.peso;

import android.content.Context;
import android.graphics.Typeface;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.autocuidado.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.text.NumberFormat;
import java.util.List;

public final class ChartPesoConfig {
    private ChartPesoConfig() {}

    public static void configurar(LineChart grafico) {
        Context context = grafico.getContext();
        int corRotulo = ContextCompat.getColor(context, R.color.color_title);
        Typeface nunito = ResourcesCompat.getFont(context, R.font.nunito);
        grafico.setNoDataTextColor(corRotulo);
        grafico.getDescription().setEnabled(false);
        grafico.getLegend().setEnabled(false);
        grafico.setDrawBorders(false);
        grafico.setDrawGridBackground(false);
        grafico.setScaleEnabled(false);
        grafico.setDragEnabled(false);
        grafico.setDoubleTapToZoomEnabled(false);
        grafico.setExtraOffsets(4f, 8f, 8f, 4f);

        XAxis semanas = grafico.getXAxis();
        semanas.setPosition(XAxis.XAxisPosition.BOTTOM);
        semanas.setDrawGridLines(false);
        semanas.setDrawAxisLine(false);
        semanas.setTextColor(corRotulo);
        semanas.setTypeface(nunito);
        semanas.setTextSize(10f);
        semanas.setGranularity(1f);
        semanas.setLabelCount(4);
        semanas.setSpaceMin(0.5f);
        semanas.setSpaceMax(0.5f);
        semanas.setAvoidFirstLastClipping(true);
        semanas.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float valor) {
                return valor < 0 ? "" : context.getString(R.string.peso_semana_abreviada, (double) valor);
            }
        });

        grafico.getAxisRight().setEnabled(false);
        YAxis eixo = grafico.getAxisLeft();
        eixo.setDrawGridLines(true);
        eixo.setDrawAxisLine(false);
        eixo.setGridColor(ContextCompat.getColor(context, R.color.chart_grid));
        eixo.setGridLineWidth(1f);
        eixo.setTextColor(corRotulo);
        eixo.setTypeface(nunito);
        eixo.setTextSize(10f);
        eixo.setLabelCount(5);
        eixo.setValueFormatter(new ValueFormatter() {
            private final NumberFormat formato = NumberFormat.getNumberInstance();

            @Override
            public String getFormattedValue(float valor) {
                formato.setMaximumFractionDigits(2);
                return formato.format(valor);
            }
        });
    }

    public static void atualizar(LineChart grafico, List<Entry> pontos, int legenda, int descricao) {
        Context context = grafico.getContext();
        if (pontos.isEmpty()) {
            grafico.clear();
            grafico.invalidate();
            return;
        }

        int corLinha = ContextCompat.getColor(context, R.color.chart_line);
        LineDataSet serie = new LineDataSet(pontos, context.getString(legenda));
        serie.setAxisDependency(YAxis.AxisDependency.LEFT);
        serie.setColor(corLinha);
        serie.setLineWidth(2.5f);
        serie.setMode(LineDataSet.Mode.LINEAR);
        serie.setDrawCircles(true);
        serie.setCircleColor(corLinha);
        serie.setCircleRadius(4.5f);
        serie.setDrawCircleHole(true);
        serie.setCircleHoleColor(ContextCompat.getColor(context, R.color.chart_circle));
        serie.setCircleHoleRadius(2.8f);
        serie.setDrawValues(false);
        serie.setDrawFilled(true);
        serie.setFillDrawable(ContextCompat.getDrawable(context, R.drawable.chart_weight_gradient));
        serie.setFillFormatter((dados, graficoDeLinha) -> grafico.getAxisLeft().getAxisMinimum());
        serie.setDrawHorizontalHighlightIndicator(false);
        serie.setDrawVerticalHighlightIndicator(false);

        grafico.setData(new LineData(serie));
        grafico.setContentDescription(context.getString(descricao));
        grafico.invalidate();
    }
}
