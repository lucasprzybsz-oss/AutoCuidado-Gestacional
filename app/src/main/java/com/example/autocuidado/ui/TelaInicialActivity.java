package com.example.autocuidado.ui;

import android.content.Intent;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.content.IntentCompat;

import com.example.autocuidado.R;
import com.example.autocuidado.firebase.FirebaseAuthService;
import com.example.autocuidado.firebase.FirebaseDuvidaRepository;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.helpers.ValidadorCadastro;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

public class TelaInicialActivity extends AppCompatActivity {

    private static final int SEMANAS_REFERENCIA = 40;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String EXTRA_PERFIL = "perfil_gestante";
    private PerfilGestante perfil;

    public static Intent criarIntent(Context context, PerfilGestante perfil) {
        return new Intent(context, TelaInicialActivity.class).putExtra(EXTRA_PERFIL, perfil);
    }

    private CardView cardMinhasDuvidas;
    private Intent telaMinhasDuvidas;

    private ListenerRegistration observacaoDuvidas;
    private TextView txtDuvidasPendentes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        perfil = IntentCompat.getSerializableExtra(getIntent(), EXTRA_PERFIL, PerfilGestante.class);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tela_principal), (view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        preencherPerfil();

        cardMinhasDuvidas = findViewById(R.id.cardMinhasDuvidas);

        txtDuvidasPendentes = findViewById(R.id.duvidasPendentes);
        atualizarContadorDuvidas(perfil == null
                ? Collections.emptyList() : perfil.getDuvidas());

        cardMinhasDuvidas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                telaMinhasDuvidas = new Intent(TelaInicialActivity.this, TelaMinhasDuvidas.class);
                startActivity(telaMinhasDuvidas);
            }
        });

    }

    private void preencherPerfil() {
        if (perfil == null) {
            return;
        }

        Gestante gestante = perfil.getGestante();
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

        List<RegistroPeso> pesos = perfil.getPesos();
        if (!pesos.isEmpty()) {
            RegistroPeso ultimoPeso = pesos.get(pesos.size() - 1);
            NumberFormat formatoPeso = NumberFormat.getNumberInstance();
            texto(R.id.txtPesoAtual).setText(getString(R.string.dashboard_weight_format,
                    formatoPeso.format(ultimoPeso.getPesoKg())));
            texto(R.id.txtDataUltimoPeso).setText(getString(R.string.dashboard_weight_date_format,
                    ultimoPeso.getData().format(FORMATO_DATA)));
        }
    }

    private TextView texto(int id) {
        return findViewById(id);
    }

    @Override
    protected void onStart() {
        super.onStart();
        String uid = new FirebaseAuthService().obterUidAtual();
        if (uid != null) {
            observacaoDuvidas = new FirebaseDuvidaRepository(uid).observar(
                    this::atualizarContadorDuvidas,
                    erro -> Toast.makeText(this, R.string.erro_carregar_duvidas,
                            Toast.LENGTH_LONG).show());
        }
    }

    @Override
    protected void onStop() {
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
