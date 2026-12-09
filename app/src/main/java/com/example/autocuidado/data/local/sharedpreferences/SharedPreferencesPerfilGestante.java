package com.example.autocuidado.data.local.sharedpreferences;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.data.mapper.PerfilGestanteJsonService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;

public final class SharedPreferencesPerfilGestante {

    private static final String ARQUIVO = "gestante_local";
    private static final String CHAVE = "perfil";

    private final SharedPreferences preferences;

    public SharedPreferencesPerfilGestante(Context context) {
        preferences = SharedPreferencesFactory.create(context, ARQUIVO);
    }

    public void salvar(String uid, PerfilGestante dados) {
        String chave = CHAVE + "_" + Objects.requireNonNull(uid);
        JSONObject perfil = PerfilGestanteJsonService.paraJson(dados);
        SharedPreferencesFactory.gravar(preferences, chave, perfil.toString());
    }


    public void remover(String uid) {
        String chave = CHAVE + "_" + Objects.requireNonNull(uid);
        preferences.edit().remove(chave).apply();
    }

    @Nullable
    public PerfilGestante carregar(String uid) {
        String chave = CHAVE + "_" + Objects.requireNonNull(uid);
        try {
            String valor = preferences.getString(chave, null);
            if (valor == null) {
                return null;
            }

            JSONObject perfil = new JSONObject(valor);
            if (perfil.has("gestante")) {
                return PerfilGestanteJsonService.deJson(perfil);
            }

            // Formatos antigos guardavam o cadastro diretamente na raiz.
            JSONObject atualizado = new JSONObject();
            atualizado.put("gestante", perfil);
            JSONArray pesos = perfil.optJSONArray("registrosPeso");
            atualizado.put("pesos", pesos == null ? new JSONArray() : pesos);
            atualizado.put("duvidas", new JSONArray());
            return PerfilGestanteJsonService.deJson(atualizado);
        } catch (JSONException | RuntimeException erro) {
            return null;
        }
    }
}
