package com.example.autocuidado.ui.home;

import android.content.Intent;
import android.view.View;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.MainActivity;
import com.example.autocuidado.ui.duvidas.TelaMinhasDuvidas;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.remote.firebase.FirebaseDuvidaRepository;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebasePesoRepository;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.data.repository.PerfilGestanteRepository;
import com.example.autocuidado.service.peso.PesoServiceImpl;
import java.util.Objects;
import com.example.autocuidado.ui.perfil.MeuPerfilDialog;
import com.example.autocuidado.ui.peso.HistoricoPesoActivity;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.validation.ValidadorCadastro;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.firestore.ListenerRegistration;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

public class TelaInicialActivity extends AppCompatActivity {

    private static final int SEMANAS_REFERENCIA = 40;
    private final FirebaseAuthService auth = new FirebaseAuthService();
    private final FirebasePesoRepository pesoRepository = new FirebasePesoRepository();
    private final PesoServiceImpl calculosPeso = new PesoServiceImpl();
    private Gestante gestante;
    private int versaoConsultaPeso;

    private String uidSessao;
    private PerfilGestanteRepository perfis;

    private ListenerRegistration observacaoDuvidas;
    private TextView txtDuvidasPendentes;
    private TextView txtPesoAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        uidSessao = auth.obterUidAtual();
        perfis = new PerfilGestanteRepository(getApplicationContext());
        PerfilGestante perfil = uidSessao == null ? null : perfis.carregar(uidSessao);
        if (perfil == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        gestante = perfil.getGestante();
        if (!ValidadorCadastro.preenchido(gestante.getEmail()) && sessaoAtual()) {
            gestante = gestante.comEmail(auth.obterEmailAtual());
        }
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tela_principal), (view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        preencherPerfil();
        View.OnClickListener abrirPerfil = v -> {
            if (sessaoAtual()) {
                MeuPerfilDialog.show(this, gestante);
            }
        };
        findViewById(R.id.linkAna).setOnClickListener(abrirPerfil);
        findViewById(R.id.VerPerfil).setOnClickListener(abrirPerfil);
        txtDuvidasPendentes = findViewById(R.id.duvidasPendentes);
        txtPesoAtual = findViewById(R.id.txtPesoAtual);
        mostrarPeso(perfil.getPesos());
        atualizarContadorDuvidas(perfil.getDuvidas());
        findViewById(R.id.cardMinhasDuvidas).setOnClickListener(v ->
                startActivity(new Intent(this, TelaMinhasDuvidas.class)));

        findViewById(R.id.cardMeuPeso).setOnClickListener(v ->
                startActivity(HistoricoPesoActivity.criarIntent(this, gestante)));
    }

    private void preencherPerfil() {
        String nome = gestante.getNome();
        if (ValidadorCadastro.preenchido(nome)) {
            String primeiroNome = nome.trim().split("\\s+", 2)[0];
            texto(R.id.txtSaudacaoGestante).setText(
                    getString(R.string.dashboard_greeting_name, primeiroNome));
        }

        LocalDate hoje = LocalDate.now();
        LocalDate dum = gestante.getDataUltimaMenstruacao();
        if (ValidadorCadastro.dataNaoAnterior(hoje, dum)) {
            long diasTotais = ChronoUnit.DAYS.between(dum, hoje);
            int semanas = (int) (diasTotais / 7);
            int dias = (int) (diasTotais % 7);
            int trimestre = semanas < 14 ? 1 : semanas < 28 ? 2 : 3;
            texto(R.id.txtTrimestreGestacional).setText(
                    getString(R.string.dashboard_trimester_number, trimestre));

            String textoSemanas = getResources().getQuantityString(
                    R.plurals.dashboard_gestation_weeks, semanas, semanas);
            String textoDias = getResources().getQuantityString(
                    R.plurals.dashboard_gestation_days, dias, dias);
            texto(R.id.txtIdadeGestacional).setText(
                    getString(R.string.dashboard_gestation_duration, textoSemanas, textoDias));

            LinearProgressIndicator indicador = findViewById(R.id.progressoGestacional);
            indicador.setMax(SEMANAS_REFERENCIA * 7);
            indicador.setProgress((int) Math.min(diasTotais, indicador.getMax()));
            texto(R.id.txtProgressoGestacional).setText(
                    getString(R.string.dashboard_gestation_progress_format, semanas, SEMANAS_REFERENCIA));
        }
    }

    private void atualizarPeso(String uid) {
        int versao = ++versaoConsultaPeso;
        pesoRepository.listarDoServidor(uid, new Callback<List<RegistroPeso>>() {
            @Override
            public void onSuccess(List<RegistroPeso> pesos) {
                if (versao != versaoConsultaPeso || !sessaoAtual()) {
                    return;
                }
                perfis.atualizarPesos(uid, pesos);
                mostrarPeso(pesos);
                txtPesoAtual.setError(null);
            }

            @Override
            public void onError(Exception erro) {
                if (versao == versaoConsultaPeso && sessaoAtual()) {
                    txtPesoAtual.setError(getString(R.string.peso_erro_carregar));
                }
            }
        });
    }

    private void mostrarPeso(List<RegistroPeso> pesos) {
        for (int i = pesos.size() - 1; i >= 0; i--) {
            RegistroPeso peso = pesos.get(i);
            if (calculosPeso.validarDataRegistro(gestante, peso.getData())) {
                String pesoFormatado = String.format(Locale.getDefault(), "%.1f", peso.getPesoKg());
                txtPesoAtual.setText(getString(R.string.dashboard_weight_last_record, pesoFormatado));
                return;
            }
        }
        txtPesoAtual.setText(R.string.dashboard_weight_empty);
    }

    private boolean sessaoAtual() {
        return uidSessao != null && Objects.equals(uidSessao, auth.obterUidAtual());
    }

    private TextView texto(int id) {
        return findViewById(id);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (gestante == null || !sessaoAtual()) {
            return;
        }
        atualizarPeso(uidSessao);
        observacaoDuvidas = new FirebaseDuvidaRepository(uidSessao).observarConfirmadas(
                duvidas -> {
                    if (sessaoAtual()) {
                        perfis.atualizarDuvidas(uidSessao, duvidas);
                        atualizarContadorDuvidas(duvidas);
                        txtDuvidasPendentes.setError(null);
                    }
                },
                erro -> txtDuvidasPendentes.setError(getString(R.string.erro_carregar_duvidas)));
    }

    @Override
    protected void onStop() {
        versaoConsultaPeso++;
        if (observacaoDuvidas != null) {
            observacaoDuvidas.remove();
            observacaoDuvidas = null;
        }
        super.onStop();
    }

    private void atualizarContadorDuvidas(List<Duvida> duvidas) {
        int pendentes = 0;
        for (Duvida duvida : duvidas) {
            if (!duvida.isConversada()) {
                pendentes++;
            }
        }
        txtDuvidasPendentes.setText(getString(R.string.total_duvidas_pendentes, pendentes));
    }
}
