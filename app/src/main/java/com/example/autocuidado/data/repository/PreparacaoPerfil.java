package com.example.autocuidado.data.repository;

import android.content.Context;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.remote.firebase.FirebaseGestanteRepository;
import com.example.autocuidado.model.Gestante;

public final class PreparacaoPerfil {
    private final PerfilGestanteRepository cache;
    private final FirebaseAuthService auth;

    public PreparacaoPerfil(Context context, FirebaseAuthService auth) {
        cache = new PerfilGestanteRepository(context.getApplicationContext());
        this.auth = auth;
    }

    public void preparar(String uid, Callback<Boolean> callback) {
        if (cache.carregar(uid) != null) {
            callback.onSuccess(true);
            return;
        }

        new FirebaseGestanteRepository().buscarPorId(uid, new Callback<Gestante>() {
            @Override
            public void onSuccess(Gestante gestante) {
                if (!uid.equals(auth.obterUidAtual())) {
                    callback.onError(new IllegalStateException("A sessão mudou durante a consulta."));
                    return;
                }
                if (gestante != null) {
                    cache.atualizarCadastro(uid, gestante);
                }
                callback.onSuccess(gestante != null);
            }

            @Override
            public void onError(Exception erro) {
                callback.onError(erro);
            }
        });
    }
}
