package com.example.autocuidado.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class Gestante {
    private String id;
    private LocalDate dataUltimaMenstruacao;
    private double pesoPreGestacional, altura;

    public Gestante(String id, LocalDate dataUltimaMenstruacao, double pesoPreGestacional, double altura) {
        this.id = id;
        this.dataUltimaMenstruacao = dataUltimaMenstruacao;
        this.pesoPreGestacional = pesoPreGestacional;
        this.altura = altura;
    }

    public String getId(){return id;}
    public int getIdadeGestacionalSemanas() {
        return (int) ChronoUnit.WEEKS.between(
                dataUltimaMenstruacao,
                LocalDate.now()
        );
    }
    public LocalDate getDataUltimaMenstruacao(){return dataUltimaMenstruacao;}
    public double getPesoPreGestacional(){return pesoPreGestacional;}
    public double getAltura(){return altura;}
}
