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
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.ui.auth.LoginActivity;
import com.example.autocuidado.ui.home.HomeFragment;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.remote.firebase.FirebaseGestanteRepository;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.data.repository.PerfilGestanteRepository;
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

        PerfilGestanteRepository armazenamento = new PerfilGestanteRepository(this);
        PerfilGestante PerfilDados = armazenamento.carregar(uid);
        if (PerfilDados != null) {
            abrirTelaInicial();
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
                armazenamento.atualizarCadastro(uid, perfil);
                abrirTelaInicial();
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

    private void abrirTelaInicial() {
        Intent intent = new Intent(this, DashboardActivity.class);
        startActivity(intent);
        finish();
    }

    private void abrirRegistro() {
        startActivity(new Intent(this, RegisterActivity.class));
        finish();
    }
}
