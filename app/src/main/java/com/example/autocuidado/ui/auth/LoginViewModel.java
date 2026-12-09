package com.example.autocuidado.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.repository.PreparacaoPerfil;

public final class LoginViewModel extends AndroidViewModel {
    enum Estado { OCIOSO, CARREGANDO, PAINEL, CADASTRO, ERRO_LOGIN, ERRO_PERFIL }

    private final FirebaseAuthService auth = new FirebaseAuthService();
    private final PreparacaoPerfil preparacao;
    private final MutableLiveData<Estado> estado = new MutableLiveData<>(Estado.OCIOSO);

    public LoginViewModel(@NonNull Application application) {
        super(application);
        preparacao = new PreparacaoPerfil(application, auth);
    }

    LiveData<Estado> estado() {
        return estado;
    }

    void consumirErro() {
        estado.setValue(Estado.OCIOSO);
    }

    void entrar(String email, String senha) {
        if (estado.getValue() == Estado.CARREGANDO) {
            return;
        }
        estado.setValue(Estado.CARREGANDO);
        auth.entrar(email, senha, new Callback<String>() {
            @Override
            public void onSuccess(String uid) {
                preparacao.preparar(uid, new Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean perfilDisponivel) {
                        estado.setValue(perfilDisponivel ? Estado.PAINEL : Estado.CADASTRO);
                    }

                    @Override
                    public void onError(Exception erro) {
                        if (uid.equals(auth.obterUidAtual())) {
                            auth.sair();
                        }
                        estado.setValue(Estado.ERRO_PERFIL);
                    }
                });
            }

            @Override
            public void onError(Exception erro) {
                estado.setValue(Estado.ERRO_LOGIN);
            }
        });
    }
}
