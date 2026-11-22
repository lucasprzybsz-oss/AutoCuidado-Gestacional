package com.example.autocuidado.interfaces;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.Gestante;

public interface GestanteRepository {
    void salvar(Gestante gestante, Callback<Void> callback);
    void buscarPorId(String uid, Callback<Gestante> callback);
}
