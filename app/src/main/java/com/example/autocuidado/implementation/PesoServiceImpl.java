package com.example.autocuidado.implementation;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.interfaces.PesoService;

// Serviço que implementa as regras de cálculo do peso na gestação
public class PesoServiceImpl implements PesoService {

    @Override public double calcularIMC(Gestante g){
        if(g == null){
            throw new NullPointerException("Gestante não pode ser nula.");
        }

        double peso = g.getPesoPreGestacional();
        double altura = g.getAltura();
        if (!Double.isFinite(peso)|| peso <=0 || !Double.isFinite(altura) || altura <=0) {
            throw new IllegalArgumentException("Peso pré-gestacional e altura devem ser positivos e finitos.");
        }
        return peso/(altura*altura);
    }

    @Override public double calcularGanhoPeso(Gestante g, RegistroPeso r){
        if(g == null || r == null){
            throw new NullPointerException("Gestante e registro não podem ser nulos.");
        }

        double pesoPreGestacional = g.getPesoPreGestacional();
        double pesoRegistrado = r.getPesoKg();

        if (!Double.isFinite(pesoPreGestacional) || pesoPreGestacional <= 0
                || !Double.isFinite(pesoRegistrado) || pesoRegistrado <= 0) {
            throw new IllegalArgumentException(
                    "Os pesos devem ser positivos e finitos.");
        }
        
        return  pesoRegistrado - pesoPreGestacional;
    }
}
