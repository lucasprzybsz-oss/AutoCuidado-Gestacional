package com.example.autocuidado.service.peso;

import com.example.autocuidado.validation.ValidadorCadastro;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

// Serviço que implementa as regras de cálculo do peso na gestação
public class PesoServiceImpl implements PesoService {

    @Override
    public boolean validarDataRegistro(Gestante gestante, LocalDate dataRegistro) {
        if (gestante == null || dataRegistro == null) {
            return false;
        }
        LocalDate dum = gestante.getDataUltimaMenstruacao();
        return dum != null && !dataRegistro.isBefore(dum) && !dataRegistro.isAfter(LocalDate.now());
    }

    @Override
    public double calcularIMC(Gestante gestante) {
        Objects.requireNonNull(gestante, "Gestante não pode ser nula.");
        return calcularIMC(gestante.getPesoPreGestacional(), gestante.getAltura());
    }

    @Override
    public double calcularIMC(Gestante gestante, RegistroPeso registro) {
        Objects.requireNonNull(gestante, "Gestante não pode ser nula.");
        Objects.requireNonNull(registro, "Registro de peso não pode ser nulo.");
        return calcularIMC(registro.getPesoKg(), gestante.getAltura());
    }

    private double calcularIMC(double peso, double altura) {
        if (!ValidadorCadastro.valorPositivo(peso) || !ValidadorCadastro.valorPositivo(altura)) {
            throw new IllegalArgumentException("Peso e altura devem ser positivos e finitos.");
        }
        return peso / (altura * altura);
    }

    @Override public double calcularGanhoPeso(Gestante g, RegistroPeso r){
        if(g == null || r == null){
            throw new NullPointerException("Gestante e registro não podem ser nulos.");
        }

        double pesoPreGestacional = g.getPesoPreGestacional();
        double pesoRegistrado = r.getPesoKg();

        if (!ValidadorCadastro.valorPositivo(pesoPreGestacional)
                || !ValidadorCadastro.valorPositivo(pesoRegistrado)) {
            throw new IllegalArgumentException(
                    "Os pesos devem ser positivos e finitos.");
        }
        
        return  pesoRegistrado - pesoPreGestacional;
    }

    @Override
    public double converter_data_semana(
            Gestante gestante,
            RegistroPeso registro
    ) {
        if (registro == null || !validarDataRegistro(gestante, registro.getData())) {
            throw new IllegalArgumentException(
                    "Data do peso fora do período gestacional."
            );
        }

        long dias = ChronoUnit.DAYS.between(gestante.getDataUltimaMenstruacao(), registro.getData());
        return dias / 7.0;
    }


}
