package com.example.autocuidado.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.MainActivity;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.validation.ValidadorCadastro;
import com.example.autocuidado.ui.register.RegisterActivity;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuthService auth;
    private EditText email;
    private EditText senha;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutSenha;
    private View entrar;
    private View recuperar;
    private View criarConta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginRoot), (view, insets) -> {
            Insets bordas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(bordas.left, bordas.top, bordas.right, bordas.bottom);
            return insets;
        });
        auth = new FirebaseAuthService();
        email = findViewById(R.id.edtEmail);
        senha = findViewById(R.id.edtPassword);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutSenha = findViewById(R.id.layoutPassword);
        entrar = findViewById(R.id.btnLogin);
        recuperar = findViewById(R.id.btnRecoverPassword);
        criarConta = findViewById(R.id.btnCreateAccount);

        entrar.setOnClickListener(v -> entrar());
        senha.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) {
                return false;
            }
            entrar.performClick();
            return true;
        });
        recuperar.setOnClickListener(v -> recuperarSenha());
        criarConta.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }

    private String lerEmail() {
        String valor = email.getText().toString().trim();
        if (ValidadorCadastro.emailValido(valor)) {
            layoutEmail.setError(null);
            return valor;
        }
        layoutEmail.setError(getString(valor.isEmpty()
                ? R.string.login_missing_email : R.string.login_invalid_email));
        email.requestFocus();
        return null;
    }

    private void entrar() {
        if (!entrar.isEnabled()) {
            return;
        }
        layoutSenha.setError(null);
        String endereco = lerEmail();
        if (endereco == null) {
            return;
        }
        String credencial = senha.getText().toString();
        if (!ValidadorCadastro.credenciaisPreenchidas(endereco, credencial)) {
            layoutSenha.setError(getString(R.string.login_missing_password));
            senha.requestFocus();
            return;
        }
        bloquearAcoes(true);
        auth.entrar(endereco, credencial, new Callback<String>() {
            @Override
            public void onSuccess(String uid) {
                if (!isFinishing() && !isDestroyed()) {
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                }
            }

            @Override
            public void onError(Exception erro) {
                mostrarResultado(R.string.login_failed);
            }
        });
    }

    private void recuperarSenha() {
        String endereco = lerEmail();
        if (endereco == null) {
            return;
        }
        bloquearAcoes(true);
        auth.redefinirSenha(endereco, new Callback<Void>() {
            @Override
            public void onSuccess(Void ignorado) {
                mostrarResultado(R.string.login_reset_sent);
            }

            @Override
            public void onError(Exception erro) {
                mostrarResultado(R.string.login_reset_failed);
            }
        });
    }

    private void bloquearAcoes(boolean bloquear) {
        entrar.setEnabled(!bloquear);
        recuperar.setEnabled(!bloquear);
        criarConta.setEnabled(!bloquear);
    }

    private void mostrarResultado(int mensagem) {
        if (!isFinishing() && !isDestroyed()) {
            bloquearAcoes(false);
            Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
        }
    }
}
