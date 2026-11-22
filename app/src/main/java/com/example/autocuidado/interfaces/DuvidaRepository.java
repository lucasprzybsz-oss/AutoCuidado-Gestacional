package com.example.autocuidado.interfaces;
import com.example.autocuidado.model.Duvida;

import java.util.List;
public interface DuvidaRepository {
    void salvar(Duvida duvida);
    List<Duvida> listar();
    void atualizar(Duvida duvida);
    void excluir(String id);
}
