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
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.DashboardActivity;
import com.google.android.material.button.MaterialButton;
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
    private MaterialButton entrar;
    private View progresso;
    private LoginViewModel login;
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
        progresso = findViewById(R.id.loginProgress);
        login = new ViewModelProvider(this).get(LoginViewModel.class);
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
        login.estado().observe(this, this::mostrarEstadoLogin);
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
        login.entrar(endereco, credencial);
    }

    private void mostrarEstadoLogin(LoginViewModel.Estado estado) {
        boolean carregando = estado == LoginViewModel.Estado.CARREGANDO;
        progresso.setVisibility(carregando ? View.VISIBLE : View.GONE);
        entrar.setText(carregando ? R.string.login_loading : R.string.login_submit);
        bloquearAcoes(carregando);

        switch (estado) {
            case PAINEL:
                Intent painel = new Intent(this, DashboardActivity.class);
                painel.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(painel);
                finish();
                break;
            case CADASTRO:
                startActivity(new Intent(this, RegisterActivity.class));
                finish();
                break;
            case ERRO_LOGIN:
            case ERRO_PERFIL:
                mostrarResultado(estado == LoginViewModel.Estado.ERRO_LOGIN
                        ? R.string.login_failed : R.string.login_profile_failed);
                login.consumirErro();
                break;
            default:
                break;
        }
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
