package com.example.autocuidado.data.repository;
import com.example.autocuidado.model.Duvida;

import java.util.List;
public interface DuvidaRepository {
    /**
     * Grava uma nova duvida
     * @throws IllegalArgumentException se o id ou a descricao forem vazios,
     *         ou se ja existir uma duvida com o mesmo id
     */
    void salvar(Duvida duvida);
    /** Devolve todas as duvidas, na ordem que foram gravadas. Lista vazia se nao tiver nenhuma */
    List<Duvida> listar();
    /**
     * Substitui a duvida de mesmo id, mantendo a posição na lista
     * Também persiste a alteração do campo conversada
     * @throws IllegalArgumentException se a descricao for vazia ou o id não existir
     */
    void atualizar(Duvida duvida);
    /** Remove a duvida com o id informado. Se o id não existir não faz nada */
    void excluir(String id);

    int contarPendentes();
}
