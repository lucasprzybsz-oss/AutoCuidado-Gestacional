package com.example.autocuidado.data.remote.firebase;

import com.example.autocuidado.validation.ValidadorCadastro;

import com.example.autocuidado.callback.Callback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

// Responsabilidade: Gabriel Olimpio
public class FirebaseAuthService {
    private final FirebaseAuth auth;

    public FirebaseAuthService() {
        auth = FirebaseAuth.getInstance();
    }

    public void cadastrar(
            String email,
            String senha,
            Callback<String> callback
    ) {
        if (!validarCredenciais(email, senha, callback)) {
            return;
        }
        auth.createUserWithEmailAndPassword(email.trim(), senha)
                .addOnCompleteListener(task -> entregarResultado(task, callback));
    }

    public void entrar(
            String email,
            String senha,
            Callback<String> callback
    ) {
        if (!validarCredenciais(email, senha, callback)) {
            return;
        }
        auth.signInWithEmailAndPassword(email.trim(), senha)
                .addOnCompleteListener(task -> entregarResultado(task, callback));
    }

    public void redefinirSenha(String email, Callback<Void> callback) {
        if (!ValidadorCadastro.emailValido(email)) {
            callback.onError(new IllegalArgumentException("Informe um e-mail válido."));
            return;
        }
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onError);
    }

    public void sair() {
        auth.signOut();
    }

    public String obterUidAtual() {
        FirebaseUser usuario = auth.getCurrentUser();
        return usuario == null ? null : usuario.getUid();
    }

    public String obterEmailAtual() {
        FirebaseUser usuario = auth.getCurrentUser();
        return usuario == null ? null : usuario.getEmail();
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
        if (tarefa.isSuccessful()) {
            AuthResult resultado = tarefa.getResult();
            FirebaseUser usuario = resultado == null ? null : resultado.getUser();
            if (usuario == null) {
                callback.onError(new IllegalStateException("Autenticação sem usuário."));
                return;
            }
            callback.onSuccess(usuario.getUid());
        } else {
            Exception e = tarefa.getException();
            callback.onError(e != null ? e : new Exception("Falha na autenticação."));
        }
    }
}
