package com.example.autocuidado.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.auth.LoginActivity;
import com.example.autocuidado.ui.home.TelaInicialActivity;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.firebase.FirebaseAuthService;
import com.example.autocuidado.firebase.FirebaseGestanteRepository;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.sharedpreference.SharedPreferencesPerfilGestante;
import com.example.autocuidado.ui.register.RegisterActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        carregarSessao();
    }

    private void carregarSessao() {

        String uid = new FirebaseAuthService().obterUidAtual();
        if (uid == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        SharedPreferencesPerfilGestante armazenamento = new SharedPreferencesPerfilGestante(this);
        Gestante perfilLocal = armazenamento.carregar(uid);
        if (perfilLocal != null) {
            abrirTelaInicial(perfilLocal);
            return;
        }

        new FirebaseGestanteRepository().buscarPorId(uid, new Callback<Gestante>() {
            @Override
            public void onSuccess(Gestante perfil) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (perfil == null) {
                    abrirRegistro();
                    return;
                }
                armazenamento.salvar(uid, perfil);
                abrirTelaInicial(perfil);
            }

            @Override
            public void onError(Exception erro) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                new AlertDialog.Builder(MainActivity.this)
                        .setMessage("Não foi possível carregar o seu cadastro.")
                        .setPositiveButton("Tentar novamente", (dialog, which) -> carregarSessao())
                        .setNegativeButton("Fechar", (dialog, which) -> finish())
                        .show();
            }
        });
    }

    private void abrirTelaInicial(Gestante perfil) {
        startActivity(TelaInicialActivity.criarIntent(this, perfil));
        finish();
    }

    private void abrirRegistro() {
        startActivity(new Intent(this, RegisterActivity.class));
        finish();
    }
}
