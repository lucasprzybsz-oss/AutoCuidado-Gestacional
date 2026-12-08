package com.example.autocuidado;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.peso.PesoServiceImpl;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PesoServiceImplTest {
    private final PesoServiceImpl servico = new PesoServiceImpl();
    private final LocalDate hoje = LocalDate.now();
    private final LocalDate dum = hoje.minusDays(185);
    private final Gestante gestante = new Gestante(dum, 68, 1.60, hoje.minusYears(30), "Ana");

    @Test
    public void aceitaDumHojeEDatasIntermediarias() {
        assertTrue(servico.validarDataRegistro(gestante, dum));
        assertTrue(servico.validarDataRegistro(gestante, dum.plusWeeks(1)));
        assertTrue(servico.validarDataRegistro(gestante, dum.plusWeeks(12)));
        assertTrue(servico.validarDataRegistro(gestante, hoje));
    }

    @Test
    public void rejeitaDatasForaDoPeriodoEDadosAusentes() {
        assertFalse(servico.validarDataRegistro(gestante, dum.minusDays(1)));
        assertFalse(servico.validarDataRegistro(gestante, hoje.plusDays(1)));
        assertFalse(servico.validarDataRegistro(null, hoje));
        assertFalse(servico.validarDataRegistro(gestante, null));
    }

    @Test
    public void converteDatasValidasEmSemanasComFracaoDeDia() {
        assertEquals(0, servico.converter_data_semana(gestante, new RegistroPeso(dum, 68)), 0);
        assertEquals(1, servico.converter_data_semana(gestante,
                new RegistroPeso(dum.plusWeeks(1), 69)), 0);
        assertEquals(12, servico.converter_data_semana(gestante,
                new RegistroPeso(dum.plusWeeks(12), 70)), 0);
        assertEquals(26 + 3.0 / 7, servico.converter_data_semana(gestante,
                new RegistroPeso(hoje, 72)), 0.000001);
        assertThrows(IllegalArgumentException.class, () -> servico.converter_data_semana(gestante,
                new RegistroPeso(hoje.plusDays(1), 72)));
    }
}
