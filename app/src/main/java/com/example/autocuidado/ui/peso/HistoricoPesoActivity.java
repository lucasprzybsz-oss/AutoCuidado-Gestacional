package com.example.autocuidado.ui.peso;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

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
import com.example.autocuidado.service.PesoServiceImpl;
import com.example.autocuidado.ui.dialog.RegisterPesoDialog;
import com.github.mikephil.charting.charts.LineChart;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public final class HistoricoPesoActivity extends AppCompatActivity {
    private static final String EXTRA_GESTANTE = "gestante";
    private final PesoServiceImpl calculos = new PesoServiceImpl();
    private final NumberFormat formatoIndicador = NumberFormat.getNumberInstance();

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
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        formatoIndicador.setMinimumFractionDigits(1);
        formatoIndicador.setMaximumFractionDigits(1);
        texto(R.id.txtPesoInicial).setText(formatarPeso(gestante.getPesoPreGestacional()));
        texto(R.id.txtIMCInicial).setText(formatoIndicador.format(calculos.calcularIMC(gestante)));
        if (!gestante.getDataUltimaMenstruacao().isAfter(LocalDate.now())) {
            texto(R.id.txtIdadeGestacional).setText(getString(R.string.peso_semana_abreviada,
                    (float) gestante.getIdadeGestacionalSemanas()));
        }
        LineChart grafico = findViewById(R.id.chartPeso);
        PesoChartConfig.configurar(grafico);
        PesoRepository repositorio = new FirebasePesoRepository();
        View botaoRegistrar = findViewById(R.id.btnRegistrarPeso);
        botaoRegistrar.setOnClickListener(v -> RegisterPesoDialog.show(this, gestante,
                registro -> salvarPeso(repositorio, uid, gestante, registro)));
        carregarPesos(repositorio, uid, gestante);
    }

    private TextView texto(int id) {
        return findViewById(id);
    }

    private String formatarPeso(double peso) {
        return getString(R.string.dashboard_weight_format, formatoIndicador.format(peso));
    }

    private void mostrarPesoAtual(Gestante gestante, RegistroPeso ultimo) {
        texto(R.id.txtPesoAtual).setText(formatarPeso(ultimo.getPesoKg()));
        double ganho = calculos.calcularGanhoPeso(gestante, ultimo);
        String variacao = formatarPeso(ganho);
        if (ganho > 0) {
            variacao = getString(R.string.peso_ganho_positivo, variacao);
        }
        texto(R.id.txtGanhoAcumulado).setText(variacao);
        TextView selo = texto(R.id.txtVariacaoPeso);
        selo.setText(variacao);
        selo.setVisibility(View.VISIBLE);
    }

    private void carregarPesos(PesoRepository repositorio, String uid, Gestante gestante) {
        LineChart grafico = findViewById(R.id.chartPeso);
        TextView status = texto(R.id.statusCarregamentoPeso);
        View botaoRegistrar = findViewById(R.id.btnRegistrarPeso);
        botaoRegistrar.setEnabled(false);
        status.setText(R.string.peso_carregando);
        status.setVisibility(View.VISIBLE);
        repositorio.listar(uid, new Callback<List<RegistroPeso>>() {
            @Override
            public void onSuccess(List<RegistroPeso> registrosCarregados) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                List<RegistroPeso> pesos = registrosCarregados.stream()
                        .filter(peso -> calculos.validarDataRegistro(gestante, peso.getData()))
                        .collect(Collectors.toList());
                PesoChartConfig.atualizar(grafico, PesoChartService.gerarPontos(gestante, pesos));
                grafico.setVisibility(View.VISIBLE);
                botaoRegistrar.setEnabled(true);
                status.setVisibility(View.GONE);
                if (!pesos.isEmpty()) {
                    mostrarPesoAtual(gestante, pesos.get(pesos.size() - 1));
                } else {
                    texto(R.id.txtPesoAtual).setText(R.string.peso_indicador_indisponivel);
                    texto(R.id.txtGanhoAcumulado).setText(R.string.peso_indicador_indisponivel);
                    texto(R.id.txtVariacaoPeso).setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(Exception erro) {
                if (!isFinishing() && !isDestroyed()) {
                    botaoRegistrar.setEnabled(true);
                    status.setText(R.string.peso_erro_carregar);
                }
            }
        });
    }

    private void salvarPeso(PesoRepository repositorio, String uid, Gestante gestante,
                            RegistroPeso registro) {
        View botaoRegistrar = findViewById(R.id.btnRegistrarPeso);
        botaoRegistrar.setEnabled(false);
        repositorio.salvar(uid, gestante, registro, new Callback<Void>() {
            @Override
            public void onSuccess(Void ignorado) {
                if (!isFinishing() && !isDestroyed()) {
                    carregarPesos(repositorio, uid, gestante);
                }
            }

            @Override
            public void onError(Exception erro) {
                if (!isFinishing() && !isDestroyed()) {
                    botaoRegistrar.setEnabled(true);
                    Toast.makeText(HistoricoPesoActivity.this, R.string.peso_erro_salvar,
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
