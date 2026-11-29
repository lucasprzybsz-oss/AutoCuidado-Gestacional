package com.example.autocuidado.firebase;

import com.example.autocuidado.callback.Callback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseUser;

// Responsabilidade: Gabriel Olimpio
public class FirebaseAuth {
    private final com.google.firebase.auth.FirebaseAuth auth;

    public FirebaseAuth() {
        auth = com.google.firebase.auth.FirebaseAuth.getInstance();
    }

    public void cadastrar(
            String email,
            String senha,
            Callback<String> callback
    ) {

    }

    public void entrar(
            String email,
            String senha,
            Callback<String> callback
    ) {

    }

    public String obterUidAtual() {
        FirebaseUser usuario = auth.getCurrentUser();
        return usuario == null ? null : usuario.getUid();
    }

    private boolean validarCredenciais(
            String email,
            String senha,
            Callback<String> callback
    ){

        if (email == null || email.trim().isEmpty()
                || senha == null || senha.isEmpty()) {
            callback.onError(
                    new IllegalArgumentException("Preencha o e-mail e a senha."));
            return false;
        }

        return true;
    }

    private void entregarResultado(
            Task<AuthResult> tarefa,
            Callback<String> callback
    ) {


    }
}

