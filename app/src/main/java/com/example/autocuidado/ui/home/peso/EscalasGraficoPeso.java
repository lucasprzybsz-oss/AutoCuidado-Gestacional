package com.example.autocuidado.ui.home.peso;

import java.util.Arrays;

final class EscalasGraficoPeso {
    private EscalasGraficoPeso() {}

    static float[] marcacoes(float[] coordenadas) {
        Arrays.sort(coordenadas);
        int quantidade = 0;
        for (float coordenada : coordenadas) {
            if (quantidade == 0 || coordenada != coordenadas[quantidade - 1]) {
                coordenadas[quantidade++] = coordenada;
            }
        }
        return Arrays.copyOf(coordenadas, quantidade);
    }

    static EscalaVertical vertical(float menor, float maior) {
        double amplitude = (double) maior - menor;
        double margem = Math.max(amplitude * 0.10, Math.max(0.05, Math.ulp(maior) * 2.0));
        double inicio = menor - margem;
        double fim = maior + margem;
        double intervalo = intervaloRegular((fim - inicio) / 4);
        double primeira = Math.floor(inicio / intervalo);
        double ultima = Math.ceil(fim / intervalo);

        float minimo = (float) Math.max(-Float.MAX_VALUE, primeira * intervalo);
        float maximo = (float) Math.min(Float.MAX_VALUE, ultima * intervalo);
        if (!Float.isFinite(maximo - minimo) && menor >= 0) {
            minimo = 0;
        }
        return new EscalaVertical(minimo, maximo);
    }

    private static double intervaloRegular(double ideal) {
        double potencia = Math.pow(10, Math.floor(Math.log10(ideal)));
        double normalizado = ideal / potencia;
        if (normalizado <= 1) {
            return potencia;
        }
        if (normalizado <= 2) {
            return 2 * potencia;
        }
        if (normalizado <= 5) {
            return 5 * potencia;
        }
        return 10 * potencia;
    }

    static final class EscalaVertical {
        final float minimo;
        final float maximo;
        EscalaVertical(float minimo, float maximo) {
            this.minimo = minimo;
            this.maximo = maximo;
        }
    }
}
