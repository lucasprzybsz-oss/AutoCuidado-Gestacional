package com.example.autocuidado.ui.home.peso;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.autocuidado.R;
import com.example.autocuidado.model.IdadeGestacional;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.renderer.XAxisRenderer;
import com.github.mikephil.charting.renderer.YAxisRenderer;
import com.github.mikephil.charting.utils.Transformer;
import com.github.mikephil.charting.utils.Utils;

import java.math.BigDecimal;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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
        configurarGrade(semanas, context);
        semanas.setDrawAxisLine(false);
        semanas.setTextColor(corRotulo);
        semanas.setTypeface(nunito);
        semanas.setTextSize(10f);
        semanas.setAvoidFirstLastClipping(false);

        Transformer transformacao = grafico.getTransformer(YAxis.AxisDependency.LEFT);
        grafico.setXAxisRenderer(new XAxisRenderer(grafico.getViewPortHandler(), semanas,
                transformacao) {
            @Override
            protected void computeAxisValues(float minimo, float maximo) {
                computeSize();
            }

            @Override
            public void renderAxisLabels(Canvas canvas) {
                renderizarRotulos(semanas, mAxisLabelPaint, transformacao, true, grafico.getWidth(),
                        () -> super.renderAxisLabels(canvas));
            }
        });

        grafico.getAxisRight().setEnabled(false);
        YAxis eixo = grafico.getAxisLeft();
        configurarGrade(eixo, context);
        eixo.setDrawAxisLine(false);
        eixo.setTextColor(corRotulo);
        eixo.setTypeface(nunito);
        eixo.setTextSize(10f);
        grafico.setRendererLeftYAxis(new YAxisRenderer(grafico.getViewPortHandler(), eixo,
                transformacao) {
            @Override
            protected void computeAxisValues(float minimo, float maximo) {
                // As entradas correspondem às coordenadas dos registros do recorte.
            }

            @Override
            public void renderAxisLabels(Canvas canvas) {
                renderizarRotulos(eixo, mAxisLabelPaint, transformacao, false, grafico.getHeight(),
                        () -> super.renderAxisLabels(canvas));
            }
        });
    }

    private static void renderizarRotulos(AxisBase eixo, Paint tinta, Transformer transformacao,
                                          boolean horizontal, int dimensao, Runnable desenhar) {
        float[] entradas = eixo.mEntries;
        int quantidade = eixo.mEntryCount;
        float[] posicoes = new float[quantidade * 2];
        for (int i = 0; i < quantidade; i++) {
            posicoes[i * 2 + (horizontal ? 0 : 1)] = entradas[i];
        }
        transformacao.pointValuesToPixel(posicoes);

        tinta.setTypeface(eixo.getTypeface());
        tinta.setTextSize(eixo.getTextSize());
        float[] rotulos = new float[quantidade];
        Set<String> rotulosVisiveis = new HashSet<>();
        int visiveis = 0;
        float fimAnterior = Float.NEGATIVE_INFINITY;
        float intervalo = Utils.convertDpToPixel(horizontal ? 6f : 3f);
        for (int ordem = 0; ordem < quantidade; ordem++) {
            int i = horizontal ? ordem : quantidade - 1 - ordem;
            float centro = posicoes[i * 2 + (horizontal ? 0 : 1)];
            String rotulo = eixo.getFormattedLabel(i);
            float metade = horizontal
                    ? tinta.measureText(rotulo) / 2f
                    : Utils.calcTextHeight(tinta, rotulo) / 2f;
            if (centro - metade >= Math.max(0, fimAnterior + intervalo)
                    && centro + metade <= dimensao && rotulosVisiveis.add(rotulo)) {
                rotulos[horizontal ? visiveis : quantidade - 1 - visiveis] = entradas[i];
                visiveis++;
                fimAnterior = centro + metade;
            }
        }

        // A filtragem vale apenas para os textos. A grade usa todas as entradas.
        eixo.mEntries = java.util.Arrays.copyOfRange(rotulos, horizontal ? 0 : quantidade - visiveis,
                horizontal ? visiveis : quantidade);
        eixo.mEntryCount = visiveis;
        try {
            desenhar.run();
        } finally {
            eixo.mEntries = entradas;
            eixo.mEntryCount = quantidade;
        }
    }

    private static void configurarGrade(AxisBase eixo,
                                        Context context) {
        eixo.setDrawGridLines(true);
        eixo.setGridColor(ContextCompat.getColor(context, R.color.chart_grid));
        eixo.setGridLineWidth(1f);
        float traco = Utils.convertDpToPixel(3f);
        eixo.enableGridDashedLine(traco, traco, 0f);
    }

    private static void configurarEscalas(LineChart grafico, LineDataSet serie, boolean imc) {
        float margemSemanas = Math.max(0.75f, (serie.getXMax() - serie.getXMin()) * 0.08f);
        grafico.getXAxis().setAxisMinimum(serie.getXMin() - margemSemanas);
        grafico.getXAxis().setAxisMaximum(serie.getXMax() + margemSemanas);

        EscalasGraficoPeso.EscalaVertical escala =
                EscalasGraficoPeso.vertical(serie.getYMin(), serie.getYMax());
        YAxis eixo = grafico.getAxisLeft();
        eixo.setAxisMinimum(escala.minimo);
        eixo.setAxisMaximum(escala.maximo);
        float[] semanas = new float[serie.getEntryCount()];
        float[] valores = new float[serie.getEntryCount()];
        Map<Float, Integer> rotulosSemanas = new HashMap<>();
        for (int i = 0; i < serie.getEntryCount(); i++) {
            Entry entrada = serie.getEntryForIndex(i);
            semanas[i] = entrada.getX();
            valores[i] = entrada.getY();
            IdadeGestacional idade = (IdadeGestacional) entrada.getData();
            rotulosSemanas.put(entrada.getX(), idade.semanasCompletas());
        }
        XAxis eixoSemanas = grafico.getXAxis();
        definirEntradas(eixoSemanas, EscalasGraficoPeso.marcacoes(semanas));
        eixoSemanas.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float valor) {
                Integer semana = rotulosSemanas.get(valor);
                return semana == null ? "" : grafico.getContext()
                        .getString(R.string.peso_semana_abreviada, semana);
            }
        });
        definirEntradas(eixo, EscalasGraficoPeso.marcacoes(valores));

        NumberFormat formato = NumberFormat.getNumberInstance();
        formato.setMaximumFractionDigits(2);
        if (imc) {
            for (int i = 1; i < eixo.mEntryCount; i++) {
                BigDecimal anterior = new BigDecimal(Float.toString(eixo.mEntries[i - 1]));
                BigDecimal atual = new BigDecimal(Float.toString(eixo.mEntries[i]));
                while (formato.format(anterior).equals(formato.format(atual))) {
                    formato.setMaximumFractionDigits(formato.getMaximumFractionDigits() + 1);
                }
            }
        } else {
            formato.setMinimumFractionDigits(1);
            formato.setMaximumFractionDigits(1);
        }
        eixo.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float valor) {
                if (!Float.isFinite(valor)) {
                    return "";
                }
                String texto = formato.format(new BigDecimal(Float.toString(valor)));
                return imc ? texto : grafico.getContext().getString(R.string.dashboard_weight_format, texto);
            }
        });
    }

    private static void definirEntradas(AxisBase eixo, float[] entradas) {
        eixo.mEntries = entradas;
        eixo.mEntryCount = entradas.length;
    }

    public static void atualizar(LineChart grafico, List<Entry> pontos, int legenda, int descricao) {
        Context context = grafico.getContext();
        List<Entry> pontosValidos = pontos.stream()
                .filter(ponto -> Float.isFinite(ponto.getX()) && Float.isFinite(ponto.getY()))
                .collect(Collectors.toList());
        if (pontosValidos.isEmpty()) {
            grafico.clear();
            grafico.invalidate();
            return;
        }

        int corLinha = ContextCompat.getColor(context, R.color.chart_line);
        LineDataSet serie = new LineDataSet(pontosValidos, context.getString(legenda));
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
        serie.setDrawHorizontalHighlightIndicator(true);
        serie.setDrawVerticalHighlightIndicator(true);
        serie.setHighLightColor(corLinha);
        serie.setHighlightLineWidth(1f);

        grafico.highlightValue(null);
        configurarEscalas(grafico, serie, legenda == R.string.painel_imc_registrado);
        grafico.setData(new LineData(serie));
        grafico.setContentDescription(context.getString(descricao));
        grafico.invalidate();
    }
}
