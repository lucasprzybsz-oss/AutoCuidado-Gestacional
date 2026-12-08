package com.example.autocuidado.data.repository;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;

import java.util.List;
public interface PesoRepository {
    /**
     * Salva um novo registro de peso associado a uma gestante.
     *
     * @param uid identificador único da gestante; não deve ser nulo ou em branco
     * @param gestante perfil usado para validar a data do registro
     * @param registro dados do registro, com peso finito maior que zero e data entre a DUM e hoje
     * @param callback callback notificado com {@code null} em caso de sucesso ou com uma exceção
     *                 em caso de entrada inválida ou falha na persistência
     * @throws NullPointerException se {@code callback} for nulo
     */
    void salvar(String uid, Gestante gestante, RegistroPeso registro, Callback<Void> callback);

    /**
     * Lista o histórico de registros de peso associados a uma gestante, em ordem crescente de data.
     *
     * @param uid identificador único da gestante; não deve ser nulo ou em branco
     * @param callback callback notificado com a lista de registros (vazia caso não haja medições)
     *                 em caso de sucesso, ou com uma exceção em caso de entrada inválida ou falha
     *                 na consulta
     * @throws NullPointerException se {@code callback} for nulo
     */
    void listar(String uid, Callback<List<RegistroPeso>> callback);
}
