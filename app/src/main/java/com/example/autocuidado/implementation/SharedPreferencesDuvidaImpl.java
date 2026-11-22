package com.example.autocuidado.implementation;
import android.content.*;

import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.interfaces.DuvidaRepository;

import org.json.*;
import java.util.*;

//Responsabilidade: Rodrigo
public class SharedPreferencesDuvidaImpl implements DuvidaRepository {
    private final SharedPreferences prefs;
    public SharedPreferencesDuvidaImpl(Context context){
        prefs = context.getSharedPreferences("duvidas_demo",Context.MODE_PRIVATE);
    }
    @Override public List<Duvida> listar(){
        List<Duvida> lista = new ArrayList<>();
        return lista;
    }
    private void gravar(List<Duvida> lista){
        JSONArray a = new JSONArray();

    }
    @Override public void salvar(Duvida d){

    }
    @Override public void atualizar(Duvida d){

    }
    @Override public void excluir(String id){
        List<Duvida> lista=listar();lista.removeIf(d->d.getId().equals(id));gravar(lista);
    }
}
