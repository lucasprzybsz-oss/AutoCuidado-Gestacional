package com.example.autocuidado.interfaces;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.RegistroPeso;

import java.util.List;
public interface PesoRepository {
    /**
     * Salva um novo registro de peso associado a uma gestante.
     *
     * @param uid identificador único da gestante; não deve ser nulo ou em branco
     * @param registro dados do registro de peso a ser salvo, com peso finito maior que zero
     *                 e data válida no formato {@code yyyy-MM-dd}
     * @param callback callback notificado com {@code null} em caso de sucesso ou com uma exceção
     *                 em caso de entrada inválida ou falha na persistência
     * @throws NullPointerException se {@code callback} for nulo
     */
    void salvar(String uid, RegistroPeso registro, Callback<Void> callback);
    void listar(String uid, Callback<List<RegistroPeso>> callback);
}
