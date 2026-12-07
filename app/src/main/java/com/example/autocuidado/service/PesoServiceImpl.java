package com.example.autocuidado.service;

import com.example.autocuidado.helpers.ValidadorCadastro;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.interfaces.PesoService;

import java.time.temporal.ChronoUnit;

// Serviço que implementa as regras de cálculo do peso na gestação
public class PesoServiceImpl implements PesoService {

    @Override public double calcularIMC(Gestante g){
        if(g == null){
            throw new NullPointerException("Gestante não pode ser nula.");
        }

        double peso = g.getPesoPreGestacional();
        double altura = g.getAltura();
        if (!ValidadorCadastro.valorPositivo(peso) || !ValidadorCadastro.valorPositivo(altura)) {
            throw new IllegalArgumentException("Peso pré-gestacional e altura devem ser positivos e finitos.");
        }
        return peso/(altura*altura);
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
        if (!ValidadorCadastro.dataNaoAnterior(registro.getData(), gestante.getDataUltimaMenstruacao())) {
            throw new IllegalArgumentException(
                    "Registro anterior à DUM."
            );
        }

        long dias = ChronoUnit.DAYS.between(gestante.getDataUltimaMenstruacao(), registro.getData());
        return dias / 7.0;
    }


}
