package com.example.autocuidado.ui.home;

import android.content.Intent;
import android.view.View;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Lifecycle;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.MainActivity;
import com.example.autocuidado.ui.duvidas.TelaMinhasDuvidas;
import com.example.autocuidado.firebase.FirebaseAuthService;
import com.example.autocuidado.firebase.FirebaseDuvidaRepository;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.firebase.FirebasePesoRepository;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.repository.PerfilGestanteRepository;
import java.util.Objects;
import com.example.autocuidado.ui.dialog.MeuPerfilDialog;
import com.example.autocuidado.ui.dialog.RegisterPesoDialog;
import com.example.autocuidado.ui.peso.HistoricoPesoActivity;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.helpers.ValidadorCadastro;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class TelaInicialActivity extends AppCompatActivity {

    private static final int SEMANAS_REFERENCIA = 40;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final FirebaseAuthService auth = new FirebaseAuthService();
    private final FirebasePesoRepository pesoRepository = new FirebasePesoRepository();
    private Gestante gestante;
    private int versaoConsultaPeso;
    private boolean salvandoPeso;
    private View botaoRegistrarPeso;

    private String uidSessao;
    private PerfilGestanteRepository perfis;

    private ListenerRegistration observacaoDuvidas;
    private TextView txtDuvidasPendentes;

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
        mostrarPeso(perfil.getPesos());
        atualizarContadorDuvidas(perfil.getDuvidas());
        findViewById(R.id.cardMinhasDuvidas).setOnClickListener(v ->
                startActivity(new Intent(this, TelaMinhasDuvidas.class)));

        botaoRegistrarPeso = findViewById(R.id.btnRegistrarPeso);
        botaoRegistrarPeso.setOnClickListener(v ->
                RegisterPesoDialog.show(this, this::salvarPeso));
        findViewById(R.id.linkHistorico).setOnClickListener(v ->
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
            }

            @Override
            public void onError(Exception erro) {
                if (versao == versaoConsultaPeso) {
                    texto(R.id.txtDataUltimoPeso).setText(R.string.peso_erro_carregar);
                }
            }
        });
    }

    private void mostrarPeso(List<RegistroPeso> pesos) {
        if (pesos.isEmpty()) {
            texto(R.id.txtPesoAtual).setText(R.string.dashboard_weight_value);
            texto(R.id.txtDataUltimoPeso).setText("");
            return;
        }
        RegistroPeso ultimo = pesos.get(pesos.size() - 1);
        texto(R.id.txtPesoAtual).setText(getString(R.string.dashboard_weight_format,
                NumberFormat.getNumberInstance().format(ultimo.getPesoKg())));
        texto(R.id.txtDataUltimoPeso).setText(getString(R.string.dashboard_weight_date_format,
                ultimo.getData().format(FORMATO_DATA)));
    }

    private boolean sessaoAtual() {
        return uidSessao != null && Objects.equals(uidSessao, auth.obterUidAtual());
    }

    private void salvarPeso(RegistroPeso registro) {
        String uid = auth.obterUidAtual();
        if (!sessaoAtual() || salvandoPeso) {
            return;
        }
        salvandoPeso = true;
        botaoRegistrarPeso.setEnabled(false);
        pesoRepository.salvar(uid, registro, new Callback<Void>() {
            @Override
            public void onSuccess(Void ignorado) {
                finalizarGravacao();
                if (getLifecycle().getCurrentState().isAtLeast(
                        Lifecycle.State.STARTED)) {
                    atualizarPeso(uid);
                }
            }

            @Override
            public void onError(Exception erro) {
                finalizarGravacao();
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(TelaInicialActivity.this, R.string.peso_erro_salvar,
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void finalizarGravacao() {
        salvandoPeso = false;
        if (!isDestroyed()) {
            botaoRegistrarPeso.setEnabled(true);
        }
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
