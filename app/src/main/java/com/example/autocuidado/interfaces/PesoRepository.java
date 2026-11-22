package com.example.autocuidado.interfaces;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.RegistroPeso;

import java.util.List;
public interface PesoRepository {
    void salvar(String uid, RegistroPeso registro, Callback<Void> callback);
    void listar(String uid, Callback<List<RegistroPeso>> callback);
}
