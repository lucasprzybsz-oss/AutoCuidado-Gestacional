package com.example.autocuidado.firebase;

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

    public String obterUidAtual() {
        FirebaseUser usuario = auth.getCurrentUser();
        return usuario == null ? null : usuario.getUid();
    }

    //função só pra teste, remover depois
    public String obterEmailAtual() {
        FirebaseUser usuario = auth.getCurrentUser();
        return usuario == null ? null : usuario.getEmail();
    }

    public boolean isUsuarioLogado() {
        return auth.getCurrentUser() != null;
    }

    public void deslogar() {
        auth.signOut();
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
            FirebaseUser usuario = auth.getCurrentUser();
            String uid = usuario == null ? null : usuario.getUid();
            callback.onSuccess(uid);
        } else {
            Exception e = tarefa.getException();
            callback.onError(e != null ? e : new Exception("Falha na autenticação."));
        }
    }
}
