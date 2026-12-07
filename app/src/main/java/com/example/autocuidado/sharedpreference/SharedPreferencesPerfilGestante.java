package com.example.autocuidado.sharedpreference;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.service.PerfilGestanteJsonService;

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

    public void salvar(String uid, Gestante dados) {
        String chave = CHAVE + "_" + Objects.requireNonNull(uid);
        JSONObject perfil = new JSONObject(PerfilGestanteJsonService.gestanteParaFirestore(dados));
        SharedPreferencesFactory.gravar(preferences, chave, perfil.toString());
    }


    @Nullable
    public Gestante carregar(String uid) {
        String chave = CHAVE + "_" + Objects.requireNonNull(uid);
        try {
            String valor = preferences.getString(chave, null);
            if (valor == null) {
                return null;
            }

            JSONObject perfil = new JSONObject(valor);
            JSONObject dados = perfil.optJSONObject("gestante");
            Gestante gestante = PerfilGestanteJsonService.gestanteDeJson(
                    dados == null ? perfil : dados);
            if (dados != null || perfil.has("registrosPeso")) {
                salvar(uid, gestante);
            }
            return gestante;
        } catch (JSONException | RuntimeException erro) {
            return null;
        }
    }
}
