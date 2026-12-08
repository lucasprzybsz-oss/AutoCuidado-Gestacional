package com.example.autocuidado.ui.peso;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.example.autocuidado.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;
import com.github.mikephil.charting.renderer.XAxisRenderer;
import com.github.mikephil.charting.renderer.YAxisRenderer;
import com.github.mikephil.charting.utils.Utils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

public final class PesoChartConfig {
    private PesoChartConfig() {}

    public static void configurar(LineChart grafico) {
        Context context = grafico.getContext();
        int corRotulo = ContextCompat.getColor(context, R.color.chart_label);

        grafico.setNoDataText(context.getString(R.string.dashboard_weight_value));
        grafico.setNoDataTextColor(corRotulo);
        grafico.getDescription().setEnabled(false);
        grafico.getLegend().setEnabled(false);
        grafico.setDrawBorders(false);
        grafico.setDrawGridBackground(false);
        grafico.setScaleEnabled(false);
        grafico.setDragEnabled(false);
        grafico.setDoubleTapToZoomEnabled(false);
        grafico.setExtraOffsets(24f, 12f, 8f, 8f);

        XAxis eixoSemanas = grafico.getXAxis();
        eixoSemanas.setPosition(XAxis.XAxisPosition.BOTTOM);
        eixoSemanas.setDrawGridLines(false);
        eixoSemanas.setDrawAxisLine(false);
        eixoSemanas.setTextColor(corRotulo);
        eixoSemanas.setTextSize(11f);
        eixoSemanas.setSpaceMin(0.5f);
        eixoSemanas.setSpaceMax(0.5f);
        eixoSemanas.setYOffset(12f);
        eixoSemanas.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float valor) {
                return context.getString(R.string.peso_semana_abreviada, (float) Math.floor(valor));
            }
        });

        grafico.getAxisLeft().setEnabled(false);
        YAxis eixoPeso = grafico.getAxisRight();
        eixoPeso.setEnabled(true);
        eixoPeso.setDrawGridLines(true);
        eixoPeso.setDrawAxisLine(false);
        eixoPeso.setDrawZeroLine(false);
        eixoPeso.setGridColor(ContextCompat.getColor(context, R.color.chart_grid));
        eixoPeso.setGridLineWidth(1f);
        eixoPeso.setTextColor(corRotulo);
        eixoPeso.setTextSize(11f);
        eixoPeso.setXOffset(10f);
        eixoPeso.setSpaceTop(15f);
        eixoPeso.setSpaceBottom(15f);
        eixoPeso.setValueFormatter(new ValueFormatter() {
            private final NumberFormat formatoPeso = NumberFormat.getNumberInstance();

            @Override
            public String getFormattedValue(float valor) {
                BigDecimal peso = new BigDecimal(Float.toString(valor)).stripTrailingZeros();
                formatoPeso.setMaximumFractionDigits(Math.max(0, peso.scale()));
                return context.getString(R.string.dashboard_weight_format, formatoPeso.format(peso));
            }
        });

        grafico.setRendererRightYAxis(new YAxisRenderer(grafico.getViewPortHandler(), eixoPeso,
                grafico.getTransformer(YAxis.AxisDependency.RIGHT)) {
            @Override
            protected void computeAxisValues(float min, float max) {
                LineData dados = grafico.getData();
                if (dados == null || dados.getDataSetCount() == 0) {
                    super.computeAxisValues(min, max);
                    return;
                }

                ILineDataSet serie = dados.getDataSetByIndex(0);
                NavigableSet<Float> pesosVisiveis = new TreeSet<>();
                float alturaUtil = grafico.getViewPortHandler().contentHeight();
                mAxisLabelPaint.setTextSize(eixoPeso.getTextSize());
                mAxisLabelPaint.setTypeface(eixoPeso.getTypeface());
                float espaco = mAxisLabelPaint.getFontSpacing() + Utils.convertDpToPixel(6f);
                float distanciaMinima = alturaUtil > 0f
                        ? espaco * (max - min) / alturaUtil : Float.POSITIVE_INFINITY;

                for (int i = serie.getEntryCount() - 1; i >= 0; i--) {
                    float peso = serie.getEntryForIndex(i).getY();
                    if (peso < min || peso > max || pesosVisiveis.contains(peso)) {
                        continue;
                    }
                    Float abaixo = pesosVisiveis.lower(peso);
                    Float acima = pesosVisiveis.higher(peso);
                    if ((abaixo == null || peso - abaixo >= distanciaMinima)
                            && (acima == null || acima - peso >= distanciaMinima)) {
                        pesosVisiveis.add(peso);
                    }
                }

                eixoPeso.mEntries = new float[pesosVisiveis.size()];
                eixoPeso.mEntryCount = pesosVisiveis.size();
                int indice = 0;
                for (float peso : pesosVisiveis) {
                    eixoPeso.mEntries[indice++] = peso;
                }
            }
        });

        grafico.setXAxisRenderer(new XAxisRenderer(grafico.getViewPortHandler(), eixoSemanas,
                grafico.getTransformer(YAxis.AxisDependency.RIGHT)) {
            @Override
            protected void computeAxisValues(float min, float max) {
                LineData dados = grafico.getData();
                if (dados == null || dados.getDataSetCount() == 0) {
                    super.computeAxisValues(min, max);
                    return;
                }

                ILineDataSet serie = dados.getDataSetByIndex(0);
                float[] posicoes = new float[serie.getEntryCount()];
                int inicio = posicoes.length;
                float pixelsPorSemana = max > min
                        ? grafico.getViewPortHandler().contentWidth() / (max - min) : 0f;
                float margem = Utils.convertDpToPixel(12f);
                mAxisLabelPaint.setTextSize(eixoSemanas.getTextSize());
                mAxisLabelPaint.setTypeface(eixoSemanas.getTypeface());
                float limiteDireito = Float.POSITIVE_INFINITY;
                int ultimaSemana = -1;

                // Prioriza o registro mais recente quando dois rótulos disputam o mesmo espaço.
                for (int i = serie.getEntryCount() - 1; i >= 0; i--) {
                    float x = serie.getEntryForIndex(i).getX();
                    int semana = (int) Math.floor(x);
                    if (x < min || x > max || semana == ultimaSemana) {
                        continue;
                    }
                    String rotulo = eixoSemanas.getValueFormatter().getAxisLabel(x, eixoSemanas);
                    float meiaLargura = mAxisLabelPaint.measureText(rotulo) / 2f;
                    float centro = (x - min) * pixelsPorSemana;
                    if (centro + meiaLargura <= limiteDireito) {
                        posicoes[--inicio] = x;
                        limiteDireito = centro - meiaLargura - margem;
                        ultimaSemana = semana;
                    }
                }

                eixoSemanas.mEntries = Arrays.copyOfRange(posicoes, inicio, posicoes.length);
                eixoSemanas.mEntryCount = posicoes.length - inicio;
                computeSize();
            }
        });
    }

    public static void atualizar(LineChart grafico, List<Entry> pontos) {
        Context context = grafico.getContext();
        if (pontos == null || pontos.isEmpty()) {
            grafico.clear();
            grafico.setContentDescription(context.getString(R.string.dashboard_weight_value));
            return;
        }

        int corLinha = ContextCompat.getColor(context, R.color.chart_line);
        LineDataSet serie = new LineDataSet(pontos, context.getString(R.string.peso_em_kg));
        serie.setAxisDependency(YAxis.AxisDependency.RIGHT);
        serie.setColor(corLinha);
        serie.setLineWidth(3f);
        serie.setMode(LineDataSet.Mode.LINEAR);
        serie.setDrawCircles(true);
        serie.setCircleColor(corLinha);
        serie.setCircleRadius(5f);
        serie.setDrawCircleHole(true);
        serie.setCircleHoleColor(ContextCompat.getColor(context, R.color.chart_circle));
        serie.setCircleHoleRadius(3f);
        serie.setDrawValues(false);
        serie.setDrawFilled(true);
        serie.setFillDrawable(ContextCompat.getDrawable(context, R.drawable.chart_weight_gradient));
        serie.setFillFormatter((dados, graficoDeLinha) -> grafico.getAxisRight().getAxisMinimum());
        serie.setDrawHorizontalHighlightIndicator(false);
        serie.setDrawVerticalHighlightIndicator(false);

        grafico.setData(new LineData(serie));
        grafico.setContentDescription(context.getString(R.string.peso_eixos));
        grafico.invalidate();
    }

}
