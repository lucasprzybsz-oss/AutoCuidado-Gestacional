package com.example.autocuidado.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.example.autocuidado.R;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.repository.PreparacaoPerfil;
import com.example.autocuidado.ui.auth.LoginActivity;
import com.example.autocuidado.ui.register.RegisterActivity;

public class MainActivity extends AppCompatActivity {
    private boolean manterSplash = true;
    private final FirebaseAuthService auth = new FirebaseAuthService();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splash = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        splash.setKeepOnScreenCondition(() -> manterSplash);
        carregarSessao();
    }

    private void carregarSessao() {
        String uid = auth.obterUidAtual();
        if (uid == null) {
            abrir(LoginActivity.class);
            return;
        }

        new PreparacaoPerfil(this, auth).preparar(uid, new Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean perfilDisponivel) {
                if (!isFinishing() && !isDestroyed()) {
                    abrir(perfilDisponivel ? DashboardActivity.class : RegisterActivity.class);
                }
            }

            @Override
            public void onError(Exception erro) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                manterSplash = false;
                new AlertDialog.Builder(MainActivity.this)
                        .setMessage(R.string.login_profile_failed)
                        .setPositiveButton(R.string.session_retry, (dialog, which) -> carregarSessao())
                        .setNegativeButton(R.string.session_close, (dialog, which) -> finish())
                        .setOnCancelListener(dialog -> finish())
                        .show();
            }
        });
    }

    private void abrir(Class<?> destino) {
        startActivity(new Intent(this, destino));
        finish();
    }
}
