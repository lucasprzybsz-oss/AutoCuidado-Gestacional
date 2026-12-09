package com.example.autocuidado;

import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.peso.PeriodoPeso;

import org.junit.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PeriodoPesoTest {
    private static final LocalDate HOJE = LocalDate.of(2026, 5, 31);

    @Test
    public void mensalIncluiHojeEAsVinteENoveDatasAnteriores() {
        RegistroPeso fora = peso(HOJE.minusDays(30));
        RegistroPeso limite = peso(HOJE.minusDays(29));
        RegistroPeso atual = peso(HOJE);
        RegistroPeso futuro = peso(HOJE.plusDays(1));
        assertEquals(Arrays.asList(limite, atual),
                PeriodoPeso.MENSAL.filtrar(Arrays.asList(fora, limite, atual, futuro), HOJE));
    }

    @Test
    public void trimestralUsaMesesCalendarioEIncluiLimite() {
        RegistroPeso fora = peso(LocalDate.of(2026, 2, 27));
        RegistroPeso limite = peso(LocalDate.of(2026, 2, 28));
        RegistroPeso atual = peso(HOJE);
        assertEquals(Arrays.asList(limite, atual),
                PeriodoPeso.TRIMESTRAL.filtrar(Arrays.asList(fora, limite, atual), HOJE));
    }

    @Test
    public void tudoPreservaOrdemEDatasDosRegistrosValidos() {
        List<RegistroPeso> registros = Arrays.asList(peso(HOJE.minusMonths(5)), peso(HOJE));
        assertEquals(registros, PeriodoPeso.TUDO.filtrar(registros, HOJE));
    }

    @Test
    public void retornaVazioQuandoNenhumRegistroCaiNoPeriodo() {
        assertTrue(PeriodoPeso.MENSAL.filtrar(Collections.singletonList(peso(HOJE.minusDays(31))),
                HOJE).isEmpty());
        assertTrue(PeriodoPeso.TUDO.filtrar(Collections.emptyList(), HOJE).isEmpty());
    }

    private RegistroPeso peso(LocalDate data) {
        return new RegistroPeso(data, 65.0);
    }
}
