package com.example.autocuidado.model;

import com.example.autocuidado.validation.ValidadorCadastro;

import java.time.LocalDate;
import java.io.Serializable;
import java.util.Objects;

public class Gestante implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDate dataUltimaMenstruacao;
    private double pesoPreGestacional, altura;
    private LocalDate dataNascimento;
    private String nome;

    public Gestante(LocalDate dataUltimaMenstruacao, double pesoPreGestacional, double altura,
                    LocalDate dataNascimento, String nome) {
        this.dataUltimaMenstruacao = Objects.requireNonNull(dataUltimaMenstruacao, "Informe a DUM.");
        if (!ValidadorCadastro.valorPositivo(pesoPreGestacional)
                || !ValidadorCadastro.valorPositivo(altura)) {
            throw new IllegalArgumentException("Peso pré-gestacional e altura devem ser positivos e finitos.");
        }
        this.pesoPreGestacional = pesoPreGestacional;
        this.altura = altura;
        this.dataNascimento = dataNascimento;
        this.nome = nome;

    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getNome() {
        return nome;
    }

    public int getIdadeGestacionalSemanas() {
        return idadeGestacionalEm(LocalDate.now()).semanasCompletas();
    }
    public IdadeGestacional idadeGestacionalEm(LocalDate data) {
        return IdadeGestacional.entre(dataUltimaMenstruacao, data);
    }

    public LocalDate getDataUltimaMenstruacao(){return dataUltimaMenstruacao;}
    public double getPesoPreGestacional(){return pesoPreGestacional;}
    public double getAltura(){return altura;}
}
