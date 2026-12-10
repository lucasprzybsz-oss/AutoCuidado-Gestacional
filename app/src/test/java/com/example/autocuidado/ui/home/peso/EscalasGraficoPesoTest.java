package com.example.autocuidado.ui.home.peso;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

public class EscalasGraficoPesoTest {
    @Test
    public void marcacoesPreservamFracoesEEliminamCoordenadasIguais() {
        float semanaFracionaria = 91 / 7f + 2 / 7f;
        assertArrayEquals(new float[] {8.5f, semanaFracionaria, 30.57f},
                EscalasGraficoPeso.marcacoes(new float[] {30.57f, semanaFracionaria, 8.5f,
                        semanaFracionaria}), 0f);
        assertArrayEquals(new float[] {26.53f, 26.531f},
                EscalasGraficoPeso.marcacoes(new float[] {26.531f, 26.53f, 26.53f}), 0f);
    }

    @Test
    public void escalaVerticalTemMargemParaValoresDecimais() {
        EscalasGraficoPeso.EscalaVertical escala = EscalasGraficoPeso.vertical(22.14f, 22.69f);
        assertTrue(escala.minimo < 22.14f);
        assertTrue(escala.maximo > 22.69f);
    }

    @Test
    public void pontoUnicoFicaDentroDeUmaEscalaNaoVazia() {
        EscalasGraficoPeso.EscalaVertical escala = EscalasGraficoPeso.vertical(63.27f, 63.27f);
        assertTrue(escala.minimo < 63.27f);
        assertTrue(escala.maximo > 63.27f);
    }
}
