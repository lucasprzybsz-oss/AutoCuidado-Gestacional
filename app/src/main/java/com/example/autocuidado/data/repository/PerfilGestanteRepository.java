package com.example.autocuidado.data.repository;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.data.local.sharedpreferences.SharedPreferencesPerfilGestante;

import java.util.Collections;
import java.util.List;

public final class PerfilGestanteRepository {
    private static final Object TRAVA_CACHE = new Object();
    private final SharedPreferencesPerfilGestante cache;

    public PerfilGestanteRepository(Context context) {
        cache = new SharedPreferencesPerfilGestante(context);
    }

    @Nullable
    public PerfilGestante carregar(String uid) {
        return cache.carregar(uid);
    }

    public void remover(String uid) {
        synchronized (TRAVA_CACHE) {
            cache.remover(uid);
        }
    }

    public void atualizarCadastro(String uid, Gestante gestante) {
        synchronized (TRAVA_CACHE) {
            PerfilGestante atual = cache.carregar(uid);
            cache.salvar(uid, atual == null
                    ? new PerfilGestante(gestante, Collections.emptyList())
                    : new PerfilGestante(gestante, atual.getPesos(), atual.getDuvidas()));
        }
    }

    public void salvarNovoCadastro(String uid, PerfilGestante perfil) {
        synchronized (TRAVA_CACHE) {
            cache.salvar(uid, perfil);
        }
    }

    public void atualizarPesos(String uid, List<RegistroPeso> pesos) {
        synchronized (TRAVA_CACHE) {
            PerfilGestante atual = cache.carregar(uid);
            if (atual != null) {
                cache.salvar(uid, new PerfilGestante(atual.getGestante(), pesos, atual.getDuvidas()));
            }
        }
    }

    public void atualizarDuvidas(String uid, List<Duvida> duvidas) {
        synchronized (TRAVA_CACHE) {
            PerfilGestante atual = cache.carregar(uid);
            if (atual != null) {
                cache.salvar(uid, new PerfilGestante(atual.getGestante(), atual.getPesos(), duvidas));
            }
        }
    }
}
