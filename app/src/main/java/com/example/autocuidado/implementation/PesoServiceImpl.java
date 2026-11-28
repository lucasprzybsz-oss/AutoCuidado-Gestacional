package com.example.autocuidado.implementation;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.interfaces.PesoService;

// Serviço que implementa as regras de cálculo do peso na gestação
public class PesoServiceImpl implements PesoService {
    @Override public double calcularIMC(Gestante g){
        return 0.0;
    }
    @Override public double calcularGanhoPeso(Gestante g, RegistroPeso r){
        return  r.getPesoKg() - g.getPesoPreGestacional();
    }
}
