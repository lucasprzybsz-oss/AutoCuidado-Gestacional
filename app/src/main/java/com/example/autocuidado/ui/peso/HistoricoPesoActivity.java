package com.example.autocuidado.ui.peso;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.content.IntentCompat;

import com.example.autocuidado.R;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.firebase.FirebaseAuthService;
import com.example.autocuidado.firebase.FirebasePesoRepository;
import com.example.autocuidado.interfaces.PesoRepository;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.PesoChartConfig;
import com.example.autocuidado.service.PesoChartService;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class HistoricoPesoActivity extends AppCompatActivity {
    private static final String EXTRA_GESTANTE = "gestante";
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static Intent criarIntent(Context context, Gestante gestante) {
        return new Intent(context, HistoricoPesoActivity.class).putExtra(EXTRA_GESTANTE, gestante);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Gestante gestante = IntentCompat.getSerializableExtra(getIntent(), EXTRA_GESTANTE, Gestante.class);
        String uid = new FirebaseAuthService().obterUidAtual();
        if (gestante == null || uid == null) {
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_historico_peso);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.historicoPeso), (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            int padding = getResources().getDimensionPixelSize(R.dimen.card_padding);
            view.setPadding(barras.left + padding, barras.top + padding,
                    barras.right + padding, barras.bottom + padding);
            return insets;
        });
        findViewById(R.id.btnVoltarHistoricoPeso).setOnClickListener(v -> finish());
        LineChart grafico = findViewById(R.id.graficoPeso);
        TextView registros = findViewById(R.id.registrosHistoricoPeso);
        PesoChartConfig.configurar(grafico, getString(R.string.dashboard_weight_value),
                getString(R.string.peso_eixos));
        PesoRepository repositorio = new FirebasePesoRepository();
        repositorio.listar(uid, new Callback<List<RegistroPeso>>() {
            @Override
            public void onSuccess(List<RegistroPeso> pesos) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (pesos.isEmpty()) {
                    registros.setText(R.string.dashboard_weight_value);
                    return;
                }
                LineDataSet serie = new LineDataSet(PesoChartService.gerarPontos(gestante, pesos),
                        getString(R.string.peso_em_kg));
                if (serie.getEntryCount() > 0) {
                    serie.setDrawValues(false);
                    grafico.setData(new LineData(serie));
                    grafico.setVisibility(View.VISIBLE);
                    findViewById(R.id.rotuloEixosPeso).setVisibility(View.VISIBLE);
                    grafico.invalidate();
                }
                NumberFormat formatoPeso = NumberFormat.getNumberInstance();
                StringBuilder linhas = new StringBuilder();
                for (int i = pesos.size() - 1; i >= 0; i--) {
                    RegistroPeso peso = pesos.get(i);
                    linhas.append(getString(R.string.peso_registro, peso.getData().format(FORMATO_DATA),
                            formatoPeso.format(peso.getPesoKg())));
                    if (i > 0) {
                        linhas.append('\n');
                    }
                }
                registros.setText(linhas);
            }

            @Override
            public void onError(Exception erro) {
                if (!isFinishing() && !isDestroyed()) {
                    registros.setText(R.string.peso_erro_carregar);
                }
            }
        });
    }
}
