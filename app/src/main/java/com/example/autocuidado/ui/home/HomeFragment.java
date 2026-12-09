package com.example.autocuidado.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.graphics.Paint;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autocuidado.R;
import com.example.autocuidado.util.NomeUtils;
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.remote.firebase.FirebaseDuvidaRepository;
import com.example.autocuidado.data.remote.firebase.FirebasePesoRepository;
import com.example.autocuidado.data.repository.PerfilGestanteRepository;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.peso.PeriodoPeso;
import com.example.autocuidado.service.peso.PesoChartService;
import com.example.autocuidado.service.peso.PesoServiceImpl;
import com.example.autocuidado.ui.MainActivity;
import com.example.autocuidado.ui.home.perfil.MeuPerfilDialog;
import com.example.autocuidado.ui.home.peso.ChartPesoConfig;
import com.example.autocuidado.ui.home.peso.RegisterPesoDialog;
import com.example.autocuidado.ui.home.peso.RegistroPesoAdapter;
import com.example.autocuidado.validation.ValidadorCadastro;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public final class HomeFragment extends Fragment {
    private static final int SEMANAS_REFERENCIA = 40;
    private static final String ESTADO_METRICA_IMC = "metricaImc";
    private static final String ESTADO_PERIODO = "periodo";
    private static final String ESTADO_LISTA_EXPANDIDA = "listaExpandida";
    private static final int LIMITE_RECENTES = 3;

    private final PesoServiceImpl calculos = new PesoServiceImpl();
    private final NumberFormat formatoIndicador = NumberFormat.getNumberInstance();
    private Gestante gestante;
    private String uid;
    private final FirebaseAuthService auth = new FirebaseAuthService();
    private final FirebasePesoRepository repositorio = new FirebasePesoRepository();
    private PerfilGestanteRepository perfis;
    private ListenerRegistration observacaoDuvidas;
    private boolean visivel;
    private boolean salvando;
    private int versaoConsultaPeso;
    private LineChart grafico;
    private RegistroPesoAdapter adapter;
    private List<RegistroPeso> registros = Collections.emptyList();
    private PeriodoPeso periodo = PeriodoPeso.TUDO;
    private boolean listaExpandida;
    private boolean exibirImc;

    public HomeFragment() {
        super(R.layout.fragment_tela_inicial);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        gestante = null;
        uid = auth.obterUidAtual();
        perfis = new PerfilGestanteRepository(requireContext().getApplicationContext());
        PerfilGestante perfil = uid == null ? null : perfis.carregar(uid);
        if (perfil == null) {
            startActivity(new Intent(requireContext(), MainActivity.class));
            requireActivity().finish();
            return;
        }
        gestante = perfil.getGestante();
        if (!ValidadorCadastro.preenchido(gestante.getEmail()) && uid.equals(auth.obterUidAtual())) {
            gestante = gestante.comEmail(auth.obterEmailAtual());
        }

        if (savedInstanceState != null) {
            periodo = PeriodoPeso.valueOf(savedInstanceState.getString(ESTADO_PERIODO, PeriodoPeso.TUDO.name()));
            listaExpandida = savedInstanceState.getBoolean(ESTADO_LISTA_EXPANDIDA);
            exibirImc = savedInstanceState.getBoolean(ESTADO_METRICA_IMC);
        }

        View.OnClickListener abrirPerfil = v -> {
            if (telaAtiva()) {
                MeuPerfilDialog.show(requireActivity(), gestante);
            }
        };
        findViewById(R.id.linkAna).setOnClickListener(abrirPerfil);
        preencherSaudacao();

        atualizarContadorDuvidas(perfil.getDuvidas());

        formatoIndicador.setMinimumFractionDigits(1);
        formatoIndicador.setMaximumFractionDigits(1);
        configurarGrafico();

        adapter = new RegistroPesoAdapter(gestante, calculos, formatoIndicador);
        RecyclerView lista = findViewById(R.id.listaRegistrosPeso);
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        lista.setAdapter(adapter);
        findViewById(R.id.btnHistoricoCompleto).setOnClickListener(v -> {
            listaExpandida = !listaExpandida;
            atualizarLista();
        });

        View.OnClickListener abrirRegistro = v -> {
            if (telaAtiva()) {
                RegisterPesoDialog.show(requireActivity(), gestante, this::salvarPeso);
            }
        };
        findViewById(R.id.btnRegistrarPeso).setOnClickListener(abrirRegistro);

        mostrarRegistros(perfil.getPesos());
    }

    @Override
    public void onStart() {
        super.onStart();
        if (gestante == null || uid == null || !uid.equals(auth.obterUidAtual())) {
            return;
        }

        visivel = true;
        preencherContexto();
        atualizarGrafico();
        if (!salvando) {
            carregarPesos();
        } else {
            habilitarRegistro(false);
        }
        final View viewObservada = requireView();

    }

    @Override
    public void onStop() {
        visivel = false;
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

    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(ESTADO_PERIODO, periodo.name());
        outState.putBoolean(ESTADO_LISTA_EXPANDIDA, listaExpandida);
        outState.putBoolean(ESTADO_METRICA_IMC, exibirImc);
        super.onSaveInstanceState(outState);
    }

    private void preencherSaudacao() {
        String nome = gestante.getNome();
        texto(R.id.txtAvatarIniciais).setText(NomeUtils.iniciais(nome));
        TextView saudacao = texto(R.id.txtSaudacaoGestante);
        if (ValidadorCadastro.preenchido(nome)) {
            String primeiroNome = nome.trim().split("\\s+", 2)[0];
            saudacao.setText(getString(R.string.dashboard_greeting_name, primeiroNome));
        } else {
            saudacao.setText(R.string.dashboard_greeting);
        }
    }

    private void preencherContexto() {
        texto(R.id.txtPesoInicial).setText(getString(R.string.painel_peso_inicial,
                formatarPeso(gestante.getPesoPreGestacional())));
        TextView imcInicial = texto(R.id.txtIMCInicial);
        double valorImc = calculos.calcularIMC(gestante);
        imcInicial.setText(formatoIndicador.format(valorImc));
        imcInicial.setContentDescription(getString(R.string.dashboard_imc_format, valorImc));
        long diasTotais = ChronoUnit.DAYS.between(gestante.getDataUltimaMenstruacao(), LocalDate.now());
        LinearProgressIndicator progresso = findViewById(R.id.progressoGestacional);
        progresso.setVisibility(diasTotais >= 0 ? View.VISIBLE : View.GONE);
        if (diasTotais >= 0) {
            int semanas = (int) (diasTotais / 7);
            int dias = (int) (diasTotais % 7);
            String semanasTexto = getResources().getQuantityString(
                    R.plurals.dashboard_gestation_weeks, semanas, semanas);
            String diasTexto = getResources().getQuantityString(
                    R.plurals.dashboard_gestation_days, dias, dias);
            TextView idade = texto(R.id.txtIdadeGestacional);
            idade.setText(getString(R.string.dashboard_gestation_duration, semanasTexto, diasTexto));
            int trimestre = semanas < 14 ? R.string.painel_primeiro_trimestre
                    : semanas < 28 ? R.string.painel_segundo_trimestre : R.string.painel_terceiro_trimestre;
            texto(R.id.txtTrimestreGestacional).setText(trimestre);
            int diasReferencia = SEMANAS_REFERENCIA * 7;
            progresso.setMax(diasReferencia);
            progresso.setProgress((int) Math.min(diasTotais, diasReferencia));
            texto(R.id.txtProgressoGestacional).setText(getString(
                    R.string.dashboard_gestation_progress_format, semanas, SEMANAS_REFERENCIA));
        }
    }

    private void configurarGrafico() {
        grafico = findViewById(R.id.chartPeso);
        ChartPesoConfig.configurar(grafico);
        grafico.setNoDataText(getString(R.string.peso_carregando));
        findViewById(R.id.infoGrafico).setOnClickListener(v -> new AlertDialog.Builder(requireContext())
                .setTitle(R.string.painel_evolucao)
                .setMessage(R.string.painel_grafico_info)
                .setPositiveButton(android.R.string.ok, null)
                .show());
        RadioGroup metricas = findViewById(R.id.metricasPeso);
        metricas.check(exibirImc ? R.id.metricaImc : R.id.metricaPeso);
        metricas.setOnCheckedChangeListener((grupo, id) -> {
            exibirImc = id == R.id.metricaImc;
            atualizarGrafico();
        });

        RadioGroup filtros = findViewById(R.id.filtrosPeso);
        filtros.check(periodo == PeriodoPeso.MENSAL ? R.id.pesoMensal
                : periodo == PeriodoPeso.TRIMESTRAL ? R.id.pesoTrimestral : R.id.pesoTudo);
        filtros.setOnCheckedChangeListener((grupo, id) -> {
            periodo = id == R.id.pesoMensal ? PeriodoPeso.MENSAL
                    : id == R.id.pesoTrimestral ? PeriodoPeso.TRIMESTRAL : PeriodoPeso.TUDO;
            atualizarGrafico();
        });
    }

    private void mostrarRegistros(List<RegistroPeso> pesos) {
        // A ordenação estável preserva o desempate por horário fornecido pelo repositório.
        registros = pesos.stream()
                .filter(peso -> calculos.validarDataRegistro(gestante, peso.getData()))
                .sorted(Comparator.comparing(RegistroPeso::getData))
                .collect(Collectors.toList());
        atualizarIndicadores();
        atualizarGrafico();
        atualizarLista();
    }

    private void atualizarIndicadores() {
        TextView pesoAtual = texto(R.id.txtPesoAtual);
        TextView ganho = texto(R.id.txtGanhoAcumulado);
        TextView imcAtual = texto(R.id.txtIMCAtual);
        TextView variacao = texto(R.id.txtVariacaoPeso);
        int quantidade = registros.size();
        if (quantidade == 0) {
            pesoAtual.setText(R.string.peso_indicador_indisponivel);
            ganho.setText(R.string.peso_indicador_indisponivel);
            imcAtual.setText(R.string.peso_indicador_indisponivel);
            imcAtual.setContentDescription(null);
            variacao.setVisibility(View.GONE);
            return;
        }

        RegistroPeso ultimo = registros.get(quantidade - 1);
        pesoAtual.setText(formatarPeso(ultimo.getPesoKg()));
        ganho.setText(formatarVariacao(calculos.calcularGanhoPeso(gestante, ultimo)));
        double valorImc = calculos.calcularIMC(gestante, ultimo);
        imcAtual.setText(formatoIndicador.format(valorImc));
        imcAtual.setContentDescription(getString(R.string.dashboard_imc_format, valorImc));
        if (quantidade > 1) {
            RegistroPeso anterior = registros.get(quantidade - 2);
            variacao.setText(getString(R.string.peso_variacao_ultimo_registro,
                    formatarVariacao(ultimo.getPesoKg() - anterior.getPesoKg())));
            variacao.setVisibility(View.VISIBLE);
        } else {
            variacao.setVisibility(View.GONE);
        }
    }

    private void atualizarGrafico() {
        int legenda = exibirImc ? R.string.painel_imc_registrado : R.string.painel_peso_registrado;
        int descricao = exibirImc ? R.string.painel_imc_eixos : R.string.peso_eixos;
        texto(R.id.legendaGrafico).setText(legenda);
        List<RegistroPeso> recorte = periodo.filtrar(registros, LocalDate.now());
        if (recorte.isEmpty()) {
            int mensagem = periodo == PeriodoPeso.TUDO
                    ? R.string.dashboard_weight_value : R.string.peso_grafico_periodo_vazio;
            grafico.setNoDataText(getString(mensagem));
            ChartPesoConfig.atualizar(grafico, Collections.emptyList(), legenda, descricao);
            grafico.setContentDescription(getString(mensagem));
        } else {
            List<Entry> pontos = exibirImc ? PesoChartService.gerarPontosImc(gestante, recorte)
                    : PesoChartService.gerarPontos(gestante, recorte);
            ChartPesoConfig.atualizar(grafico, pontos, legenda, descricao);
        }
    }

    private void atualizarLista() {
        int quantidade = registros.size();
        int limite = listaExpandida ? quantidade : Math.min(quantidade, LIMITE_RECENTES);
        List<RegistroPeso> recentes = new ArrayList<>(registros.subList(quantidade - limite, quantidade));
        Collections.reverse(recentes);
        adapter.mostrar(recentes);
        TextView acao = texto(R.id.btnHistoricoCompleto);
        acao.setVisibility(quantidade > LIMITE_RECENTES ? View.VISIBLE : View.GONE);
        acao.setText(listaExpandida ? R.string.peso_recolher_historico : R.string.painel_ver_historico);
        acao.setPaintFlags(acao.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        TextView vazio = texto(R.id.statusRegistrosPeso);
        vazio.setText(R.string.dashboard_weight_empty);
        vazio.setVisibility(registros.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void carregarPesos() {
        habilitarRegistro(false);
        TextView status = texto(R.id.statusCarregamentoPeso);
        status.setText(R.string.peso_carregando);
        status.setVisibility(View.VISIBLE);
        int versao = ++versaoConsultaPeso;
        repositorio.listarDoServidor(uid, new Callback<List<RegistroPeso>>() {
            @Override
            public void onSuccess(List<RegistroPeso> pesos) {
                if (telaAtiva() && versao == versaoConsultaPeso) {
                    perfis.atualizarPesos(uid, pesos);
                    mostrarRegistros(pesos);
                    status.setVisibility(View.GONE);
                    habilitarRegistro(true);
                }
            }

            @Override
            public void onError(Exception erro) {
                if (telaAtiva() && versao == versaoConsultaPeso) {
                    status.setText(R.string.peso_erro_carregar);
                    if (registros.isEmpty()) {
                        grafico.setNoDataText(getString(R.string.peso_erro_carregar));
                        grafico.setContentDescription(getString(R.string.peso_erro_carregar));
                        grafico.invalidate();
                    }
                    habilitarRegistro(true);
                }
            }
        });
    }

    private void salvarPeso(RegistroPeso registro) {
        if (!telaAtiva() || salvando) {
            return;
        }
        salvando = true;
        habilitarRegistro(false);
        repositorio.salvar(uid, gestante, registro, new Callback<Void>() {
            @Override
            public void onSuccess(Void ignorado) {
                salvando = false;
                if (telaAtiva()) {
                    carregarPesos();
                }
            }

            @Override
            public void onError(Exception erro) {
                salvando = false;
                if (telaAtiva()) {
                    habilitarRegistro(true);
                    Toast.makeText(requireContext(), R.string.peso_erro_salvar,
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private boolean telaAtiva() {
        return visivel && isAdded() && getView() != null
                && uid != null && uid.equals(auth.obterUidAtual())
                && !requireActivity().isFinishing();
    }

    private void habilitarRegistro(boolean habilitado) {
        findViewById(R.id.btnRegistrarPeso).setEnabled(habilitado);
    }

    @Override
    public void onDestroyView() {
        visivel = false;
        versaoConsultaPeso++;
        if (observacaoDuvidas != null) {
            observacaoDuvidas.remove();
            observacaoDuvidas = null;
        }
        RecyclerView lista = requireView().findViewById(R.id.listaRegistrosPeso);
        lista.setAdapter(null);
        grafico = null;
        adapter = null;
        super.onDestroyView();
    }

    private <T extends View> T findViewById(int id) {
        return requireView().findViewById(id);
    }

    private TextView texto(int id) {
        return findViewById(id);
    }

    private String formatarPeso(double peso) {
        return getString(R.string.dashboard_weight_format, formatoIndicador.format(peso));
    }

    private String formatarVariacao(double peso) {
        String valor = formatarPeso(peso);
        return peso > 0 ? getString(R.string.peso_ganho_positivo, valor) : valor;
    }
}
