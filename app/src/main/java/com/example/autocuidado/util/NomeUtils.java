package com.example.autocuidado.util;

import java.util.Locale;

public final class NomeUtils {
    private NomeUtils() {}

    public static String iniciais(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return "";
        }

        String[] partes = nome.trim().split("\\s+");
        String iniciais = primeiraLetra(partes[0]);
        if (partes.length > 1) {
            iniciais += primeiraLetra(partes[partes.length - 1]);
        }
        return iniciais.toUpperCase(Locale.getDefault());
    }

    private static String primeiraLetra(String palavra) {
        return palavra.substring(0, palavra.offsetByCodePoints(0, 1));
    }
}
