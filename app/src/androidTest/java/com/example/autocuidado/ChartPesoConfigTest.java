package com.example.autocuidado;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.peso.PesoChartService;
import com.example.autocuidado.ui.home.peso.ChartPesoConfig;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ChartPesoConfigTest {
    @Test
    public void renderizaPesoEImcComValoresValidosEOverflow() {
        var instrumentacao = InstrumentationRegistry.getInstrumentation();
        instrumentacao.runOnMainSync(() -> {
            Context contexto = instrumentacao.getTargetContext();
            LineChart grafico = new LineChart(contexto);
            grafico.layout(0, 0, 640, 400);
            ChartPesoConfig.configurar(grafico);
            Bitmap bitmap = Bitmap.createBitmap(640, 400, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);

            LocalDate hoje = LocalDate.now();
            Gestante gestante = new Gestante(hoje.minusWeeks(30), 80, 1.65, null, "Teste");
            var normal = new RegistroPeso(hoje.minusDays(1), 85);
            var extremo = new RegistroPeso(hoje, Double.MAX_VALUE);

            for (boolean imc : new boolean[] {false, true}) {
                int legenda = imc ? R.string.painel_imc_registrado : R.string.painel_peso_registrado;
                List<RegistroPeso> registros = Arrays.asList(normal, extremo);
                List<Entry> pontos = imc ? PesoChartService.gerarPontosImc(gestante, registros)
                        : PesoChartService.gerarPontos(gestante, registros);
                assertEquals(Float.POSITIVE_INFINITY, pontos.get(1).getY(), 0f);
                ChartPesoConfig.atualizar(grafico, pontos, legenda, R.string.peso_eixos);
                grafico.draw(canvas);
                YAxis eixo = grafico.getAxisLeft();
                assertEquals(1, grafico.getData().getEntryCount());
                assertTrue(Float.isFinite(eixo.getAxisMaximum()));
                assertEquals("", eixo.getValueFormatter().getFormattedValue(Float.POSITIVE_INFINITY));
                assertEquals("", eixo.getValueFormatter().getFormattedValue(Float.NaN));
                ChartPesoConfig.atualizar(grafico, Collections.singletonList(pontos.get(1)),
                        legenda, R.string.peso_eixos);
                grafico.draw(canvas);
                assertNull(grafico.getData());
            }
            Entry limite = new Entry(30, Float.MAX_VALUE, pontosIdade(gestante, normal));
            ChartPesoConfig.atualizar(grafico, Collections.singletonList(limite),
                    R.string.painel_peso_registrado, R.string.peso_eixos);
            grafico.draw(canvas);
            assertTrue(Float.isFinite(grafico.getAxisLeft().getAxisMaximum()));
            bitmap.recycle();
        });
    }

    private Object pontosIdade(Gestante gestante, RegistroPeso registro) {
        return gestante.idadeGestacionalEm(registro.getData());
    }
}
