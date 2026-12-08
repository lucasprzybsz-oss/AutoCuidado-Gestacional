package com.example.autocuidado.data.repository;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;

public interface GestanteRepository {
    void salvar(Gestante gestante,String uid, Callback<Void> callback);
    void salvarCadastro(PerfilGestante perfil, String uid, Callback<Void> callback);
    void buscarPorId(String uid, Callback<Gestante> callback);
}
