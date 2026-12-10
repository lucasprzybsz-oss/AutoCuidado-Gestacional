package com.example.autocuidado;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.IdadeGestacional;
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
    @Test
    public void preservaSemanasCompletasAteAViradaDaSemana() {
        LocalDate referencia = LocalDate.of(2025, 1, 1);
        Gestante perfil = new Gestante(referencia, 68, 1.60, null, "Ana");
        int[][] casos = {{30, 0}, {30, 3}, {30, 6}, {31, 0}};
        for (int[] caso : casos) {
            int semanas = caso[0];
            int dias = caso[1];
            RegistroPeso registro = new RegistroPeso(referencia.plusWeeks(semanas).plusDays(dias), 78);
            IdadeGestacional idade = servico.calcularIdadeGestacional(perfil, registro);
            assertEquals(semanas, idade.semanasCompletas());
            assertEquals(dias, idade.diasRestantes());
            assertEquals(semanas + dias / 7.0, idade.semanasFracionarias(), 1e-9);
        }
    }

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
    public void calculaImcPreGestacionalEImcDeCadaRegistroComAMesmaAltura() {
        assertEquals(26.5625, servico.calcularIMC(gestante), 0.000001);
        assertEquals(28.125, servico.calcularIMC(gestante, new RegistroPeso(hoje, 72)), 0.000001);
        assertEquals(25.0, servico.calcularIMC(gestante, new RegistroPeso(dum.plusWeeks(1), 64)), 0.000001);
    }

    @Test
    public void rejeitaImcSemRegistroOuSemDadosDaGestante() {
        RegistroPeso registro = new RegistroPeso(hoje, 72);
        assertThrows(NullPointerException.class, () -> servico.calcularIMC(gestante, null));
        assertThrows(NullPointerException.class, () -> servico.calcularIMC(null, registro));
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
