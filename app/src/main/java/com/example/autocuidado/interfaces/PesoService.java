package com.example.autocuidado.interfaces;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;

public interface PesoService {
    double calcularIMC(Gestante gestante);
    double calcularGanhoPeso(Gestante gestante, RegistroPeso registro);
}
