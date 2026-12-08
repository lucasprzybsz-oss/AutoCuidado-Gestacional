package com.example.autocuidado.validation;

import android.util.Patterns;

import java.time.LocalDate;

public final class ValidadorCadastro {

    private ValidadorCadastro() {}

    public static boolean preenchido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean emailValido(String email) {
        return preenchido(email) && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean senhaValida(String senha) {
        return senha != null && senha.length() >= 6;
    }

    public static boolean credenciaisPreenchidas(String email, String senha) {
        return preenchido(email) && senha != null && !senha.isEmpty();
    }

    public static boolean valorPositivo(double valor) {
        return Double.isFinite(valor) && valor > 0;
    }

    public static boolean dataNaoAnterior(LocalDate data, LocalDate referencia) {
        return data != null && referencia != null && !data.isBefore(referencia);
    }

    public static boolean dataAteHoje(LocalDate data) {
        return data != null && !data.isAfter(LocalDate.now());
    }

    public static boolean dataAteHoje(String data) {
        return ValidadorData.isDataValida(data) && dataAteHoje(LocalDate.parse(data));
    }

    public static boolean dadosGestanteValidos(String nome, String nascimento, String dum,
                                               double pesoInicial, double pesoAtual, int alturaCm) {
        return preenchido(nome) && dataAteHoje(nascimento) && dataAteHoje(dum)
                && valorPositivo(pesoInicial) && valorPositivo(pesoAtual) && valorPositivo(alturaCm);
    }

    public static Double validarPesoDigitado(String valor) {
        String texto = valor.trim().replace(',', '.');
        if (!texto.matches("[0-9]+(\\.[0-9]+)?")) {
            return null;
        }
        double peso = Double.parseDouble(texto);
        return valorPositivo(peso) ? peso : null;
    }

    public static Integer validarAlturaDigitada(String valor) {
        try {
            int altura = Integer.parseInt(valor.trim());
            return valorPositivo(altura) ? altura : null;
        } catch (NumberFormatException erro) {
            return null;
        }
    }

    public static boolean registroPesoValido(String data, Double peso) {
        return ValidadorData.isDataValida(data) && peso != null && valorPositivo(peso);
    }
}
