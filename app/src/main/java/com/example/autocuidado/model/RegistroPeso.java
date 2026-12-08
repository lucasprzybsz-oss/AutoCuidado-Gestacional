package com.example.autocuidado.model;

import com.example.autocuidado.validation.ValidadorCadastro;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class RegistroPeso implements Serializable {
    private static final long serialVersionUID = 1L;

    private final LocalDate data;
    private final double pesoKg;

    public RegistroPeso(LocalDate data, double pesoKg) {
        this.data = Objects.requireNonNull(data, "Informe a data do peso.");
        if (!ValidadorCadastro.valorPositivo(pesoKg)) {
            throw new IllegalArgumentException("Informe um peso positivo e finito.");
        }
        this.pesoKg = pesoKg;
    }


    public LocalDate getData() {
        return data;
    }

    public double getPesoKg() {
        return pesoKg;
    }
}
