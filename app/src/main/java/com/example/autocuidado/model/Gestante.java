package com.example.autocuidado.model;

import com.example.autocuidado.validation.ValidadorCadastro;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.io.Serializable;
import java.util.Objects;

public class Gestante implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDate dataUltimaMenstruacao;
    private double pesoPreGestacional, altura;
    private LocalDate dataNascimento;
    private String nome;
    private final String email;

    public Gestante(LocalDate dataUltimaMenstruacao, double pesoPreGestacional, double altura, LocalDate dataNascimento, String nome) {
        this(dataUltimaMenstruacao, pesoPreGestacional, altura, dataNascimento, nome, null);
    }

    public Gestante(LocalDate dataUltimaMenstruacao, double pesoPreGestacional, double altura,
                    LocalDate dataNascimento, String nome, String email) {
        this.dataUltimaMenstruacao = Objects.requireNonNull(dataUltimaMenstruacao, "Informe a DUM.");
        if (!ValidadorCadastro.valorPositivo(pesoPreGestacional)
                || !ValidadorCadastro.valorPositivo(altura)) {
            throw new IllegalArgumentException("Peso pré-gestacional e altura devem ser positivos e finitos.");
        }
        this.pesoPreGestacional = pesoPreGestacional;
        this.altura = altura;
        this.dataNascimento = dataNascimento;
        this.nome = nome;
        this.email = email;

    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public Gestante comEmail(String email) {
        return new Gestante(dataUltimaMenstruacao, pesoPreGestacional, altura,
                dataNascimento, nome, email);
    }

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
