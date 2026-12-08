package com.example.autocuidado.data.local.sharedpreferences;
import android.content.*;

import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.data.repository.DuvidaRepository;

import org.json.*;
import java.util.*;

//Responsabilidade: Giseli
public class SharedPreferencesDuvidaImpl implements DuvidaRepository {
    private static final String CHAVE = "registros";
    private final SharedPreferences prefs;

    public SharedPreferencesDuvidaImpl(Context context){
        prefs = SharedPreferencesFactory.create(context, "duvidas_demo");
    }

    @Override public List<Duvida> listar(){
        List<Duvida> lista = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(prefs.getString(CHAVE, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                lista.add(new Duvida(
                        o.getString("id"),
                        o.optString("categoria", ""),
                        o.getString("descricao"),
                        o.optString("dataCriacao", ""),
                        o.optBoolean("conversada", false)));
            }
        } catch (JSONException e) {
            // JSON corrompido: abre sem dúvidas em vez de travar o app
            return new ArrayList<>();
        }
        return lista;
    }

    private void gravar(List<Duvida> lista){
        JSONArray a = new JSONArray();
        try {
            for (Duvida d : lista) {
                JSONObject o = new JSONObject();
                o.put("id", d.getId());
                o.put("categoria", d.getCategoria());
                o.put("descricao", d.getDescricao());
                o.put("dataCriacao", d.getDataCriacao());
                o.put("conversada", d.isConversada());
                a.put(o);
            }
        } catch (JSONException e) {
            // Falhou antes de gravar: nada foi alterado em disco
            throw new IllegalStateException("Falha ao converter as dúvidas para JSON.", e);
        }
        SharedPreferencesFactory.gravar(prefs, CHAVE, a.toString());
    }

    @Override public void salvar(Duvida d){
        validar(d);
        List<Duvida> lista = listar();
        for (Duvida existente : lista) {
            if (existente.getId().equals(d.getId())) {
                throw new IllegalArgumentException("Já existe uma dúvida com este identificador.");
            }
        }
        lista.add(aparar(d));
        gravar(lista);
    }

    @Override public void atualizar(Duvida d){
        validar(d);
        List<Duvida> lista = listar();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(d.getId())) {
                lista.set(i, aparar(d)); // mesma posição: a ordem não muda
                gravar(lista);
                return;
            }
        }
        throw new IllegalArgumentException("Dúvida não encontrada.");
    }

    @Override public void excluir(String id){
        List<Duvida> lista=listar();lista.removeIf(d->d.getId().equals(id));gravar(lista);
    }

    @Override
    public int contarPendentes() {
        int total = 0;

        for (Duvida duvida : listar()) {
            if (!duvida.isConversada()) {
                total++;
            }
        }

        return total;
    }

    private void validar(Duvida d){
        if (d == null) {
            throw new IllegalArgumentException("Dúvida inválida.");
        }
        if (d.getId() == null || d.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("O identificador da dúvida é obrigatório.");
        }
        if (d.getDescricao() == null || d.getDescricao().trim().isEmpty()) {
            throw new IllegalArgumentException("A descrição não pode ficar vazia.");
        }
    }

    // Devolve uma cópia com a descrição sem espaços nas pontas,
    // sem alterar o objeto que a tela passou.
    private Duvida aparar(Duvida d){
        return new Duvida(d.getId(), d.getCategoria(), d.getDescricao().trim(),
                d.getDataCriacao(), d.isConversada());
    }
}