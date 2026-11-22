package com.example.autocuidado.implementation;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.interfaces.PesoService;

// Responsabilidade: Rodrigo
public class PesoServiceImpl implements PesoService {
    @Override public double calcularIMC(Gestante g){
        return 0.0;
    }
    @Override public double calcularGanhoPeso(Gestante g, RegistroPeso r){
        return  r.getPesoKg() - g.getPesoPreGestacional();
    }
}
