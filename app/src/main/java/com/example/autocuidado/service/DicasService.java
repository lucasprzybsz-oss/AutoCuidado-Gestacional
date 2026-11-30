package com.example.autocuidado.service;

import java.time.LocalDate;

public class DicasService {

    public static int proximaDica(int indice, int quantidade) {
        return (indice + 1) % quantidade;
    }

    public static int dicaAnterior(int indice, int quantidade) {
        return (indice + quantidade - 1) % quantidade;
    }

    public static int dicaDoDia(int quantidade) {
        return (int) Math.floorMod(
                LocalDate.now().toEpochDay(),
                (long) quantidade
        );
    }
}
