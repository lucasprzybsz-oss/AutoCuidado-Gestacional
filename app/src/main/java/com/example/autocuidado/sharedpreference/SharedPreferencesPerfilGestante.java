package com.example.autocuidado.sharedpreference;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.service.PerfilGestanteJsonService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.format.DateTimeParseException;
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


    @Nullable
    public PerfilGestante carregar(String uid) {
        return carregarDaChave(CHAVE + "_" + Objects.requireNonNull(uid));
    }

    @Nullable
    private PerfilGestante carregarDaChave(String chave) {
        try {
            String valor = preferences.getString(chave, null);
            if (valor == null) {
                return null;
            }

            JSONObject perfil = new JSONObject(valor);
            if (!perfil.has("gestante")) {
                // Formato gravado pelas versões anteriores.
                JSONObject formatoAtual = new JSONObject();
                formatoAtual.put("gestante", perfil);
                formatoAtual.put("pesos", perfil.getJSONArray("registrosPeso"));
                formatoAtual.put("duvidas", new JSONArray());
                perfil = formatoAtual;
            }
            return PerfilGestanteJsonService.deJson(perfil);
        } catch (JSONException | DateTimeParseException | IllegalArgumentException
                 | ClassCastException erro) {
            return null;
        }
    }
}
