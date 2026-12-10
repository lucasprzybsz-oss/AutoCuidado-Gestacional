package com.example.autocuidado.service.peso;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.IdadeGestacional;
import com.example.autocuidado.model.RegistroPeso;

import java.time.LocalDate;

public interface PesoService {

    boolean validarDataRegistro(Gestante gestante, LocalDate dataRegistro);

    /**
     * Calcula o Índice de Massa Corporal (IMC) pré-gestacional de uma gestante.
     *
     * @param g objeto contendo os dados da gestante (peso pré-gestacional em kg e altura em metros)
     * @return o valor do IMC calculado pela fórmula peso / (altura * altura)
     * @throws NullPointerException se a gestante informada for nula
     * @throws IllegalArgumentException se o peso ou a altura forem menores ou iguais a zero, ou não forem finitos
     */
    double calcularIMC(Gestante g);

    /** Calcula o IMC numérico para o peso de um registro, usando a altura cadastrada. */
    double calcularIMC(Gestante gestante, RegistroPeso registro);

    /**
     * Calcula o ganho de peso em relação ao peso pré-gestacional.
     *
     * @param gestante objeto contendo os dados da gestante
     * @param registro objeto contendo o registro atual de peso em kg
     * @return peso registrado menos o peso pré-gestacional; pode ser negativo
     * @throws NullPointerException se a gestante ou o registro de peso forem nulos
     * @throws IllegalArgumentException se algum dos pesos for menor ou igual a zero,
     *                                  ou não for finito
     */
    double calcularGanhoPeso(Gestante gestante, RegistroPeso registro);


    IdadeGestacional calcularIdadeGestacional(Gestante gestante, RegistroPeso registro);

    default double converter_data_semana(Gestante gestante, RegistroPeso registro) {
        return calcularIdadeGestacional(gestante, registro).semanasFracionarias();
    }




}
