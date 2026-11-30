package com.example.autocuidado.model;

import java.time.LocalDate;

public class RegistroPeso {
    private String id;
    private LocalDate data;
    private double pesoKg;

    public RegistroPeso(String id, LocalDate data, double pesoKg) {
        this.id = id;
        this.data = data;
        this.pesoKg = pesoKg;
    }

    public String getId() {
        return id;
    }

    public LocalDate getData() {
        return data;
    }

    public double getPesoKg() {
        return pesoKg;
    }
}
