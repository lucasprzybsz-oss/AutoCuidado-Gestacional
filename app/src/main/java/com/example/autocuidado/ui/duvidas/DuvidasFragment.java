package com.example.autocuidado.ui.duvidas;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autocuidado.R;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.remote.firebase.FirebaseDuvidaRepository;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.ui.animation.DuvidaItemAnimator;
import com.example.autocuidado.ui.duvidas.service.DuvidasRecyclerViewAdapater;
import com.example.autocuidado.ui.duvidas.service.RegisterDuvidaDialog;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class DuvidasFragment extends Fragment
        implements OnDuvidaEstadoAlteradoListener {

    private static final String ESTADO_CONVERSADAS = "mostrarConversadas";
    private boolean mostrarConversadas;
    private boolean carregando;
    private boolean falhaCarregamento;
    private final List<Duvida> duvidasVisiveis = new ArrayList<>();
    private final List<Duvida> duvidaList = new ArrayList<>();
    private final Map<String, Saida> saidas = new LinkedHashMap<>();
    private int animacoesEmCurso;
    private final FirebaseAuthService auth = new FirebaseAuthService();
    private TextView txtDiscussedCount, txtPendingCount;
    private FloatingActionButton btnNewQuestion;
    private RecyclerView recyclerViewMinhasDuvidas;
    private FirebaseDuvidaRepository duvidaRepository;
    private ListenerRegistration observacao;
    private DuvidasRecyclerViewAdapater duvidasAdapater;
    private String uid;
    private boolean visivel;
    private int versaoObservacao;

    public DuvidasFragment() {
        super(R.layout.fragment_tela_minhas_duvidas);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        uid = auth.obterUidAtual();
        if (uid == null) {
            requireActivity().finish();
            return;
        }
        duvidaRepository = new FirebaseDuvidaRepository(uid);
        carregando = true;
        falhaCarregamento = false;
        if (savedInstanceState != null) {
            mostrarConversadas = savedInstanceState.getBoolean(ESTADO_CONVERSADAS);
        }
        inicializarViews(view);
        inicializarRecyclerView();
        atualizarContadores();
        inicializarEventos();
        view.findViewById(R.id.filtroPendentes).setOnClickListener(v -> selecionarFiltro(false));
        view.findViewById(R.id.filtroConversadas).setOnClickListener(v -> selecionarFiltro(true));
        atualizarFiltro();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (duvidaRepository == null || !uid.equals(auth.obterUidAtual())) return;
        visivel = true;
        final int versao = ++versaoObservacao;
        observacao = duvidaRepository.observar(duvidas -> {
            if (!telaAtiva() || versao != versaoObservacao) return;
            duvidaList.clear();
            duvidaList.addAll(duvidas);
            carregando = false;
            falhaCarregamento = false;
            atualizarContadores();
            atualizarFiltro();
        }, erro -> {
            if (!telaAtiva() || versao != versaoObservacao) return;
            carregando = false;
            falhaCarregamento = true;
            atualizarEstadoLista();
            mostrarErro(R.string.erro_carregar_duvidas);
        });
    }

    @Override
    public void onStop() {
        encerrarObservacao();
        super.onStop();
    }

    private void encerrarObservacao() {
        visivel = false;
        versaoObservacao++;
        if (observacao != null) {
            observacao.remove();
            observacao = null;
        }
    }

    @Override
    public void onDestroyView() {
        encerrarObservacao();
        if (recyclerViewMinhasDuvidas != null) recyclerViewMinhasDuvidas.setAdapter(null);
        recyclerViewMinhasDuvidas = null;
        duvidasAdapater = null;
        txtDiscussedCount = null;
        txtPendingCount = null;
        btnNewQuestion = null;
        duvidaRepository = null;
        duvidaList.clear();
        duvidasVisiveis.clear();
        saidas.clear();
        animacoesEmCurso = 0;
        uid = null;
        super.onDestroyView();
    }

    @Override
    public void onEstadoAlterado(Duvida duvida, boolean conversada) {
        if (!telaAtiva() || saidas.containsKey(duvida.getId())) return;
        alterarEstado(duvida.getId(), conversada, true);
    }

    private void alterarEstado(String id, boolean conversada, boolean oferecerDesfazer) {
        if (!telaAtiva() || id == null || id.isEmpty() || saidas.containsKey(id)) return;
        final View origem = requireView();
        Runnable sucesso = () -> {
            if (!oferecerDesfazer || !telaAtiva() || getView() != origem) return;
            Snackbar.make(origem, conversada ? R.string.duvida_marcada_conversada
                            : R.string.duvida_marcada_pendente, Snackbar.LENGTH_LONG)
                    .setAnchorView(btnNewQuestion)
                    .setAction(R.string.duvida_desfazer, v -> {
                        if (getView() == origem) alterarEstado(id, !conversada, false);
                    })
                    .show();
        };

        if (conversada && oferecerDesfazer) {
            int posicao = posicaoVisivel(id);
            if (posicao >= 0) {
                Duvida duvida = duvidasVisiveis.get(posicao);
                executarSaida(duvida, false, sucesso);
                return;
            }
        }

        duvidaRepository.atualizarEstado(id, conversada)
                .addOnSuccessListener(ignorado -> sucesso.run())
                .addOnFailureListener(erro -> {
                    if (!telaAtiva() || getView() != origem) return;
                    restaurarEstadoDoCard(id);
                    mostrarErro(R.string.erro_gravar_duvida);
                });
    }

    private void executarSaida(Duvida duvida, boolean exclusao, Runnable sucesso) {
        String id = duvida.getId();
        if (id == null || id.isEmpty() || saidas.containsKey(id)) return;

        final View origem = requireView();
        Saida saida = new Saida(duvida, posicaoVisivel(id));
        saidas.put(id, saida);
        Task<Void> tarefa = exclusao ? duvidaRepository.excluir(id)
                : duvidaRepository.atualizarEstado(id, true);
        tarefa.addOnSuccessListener(ignorado -> {
            if (getView() != origem || saidas.get(id) != saida || !uid.equals(auth.obterUidAtual())) return;
            int posicao = posicaoVisivel(id);
            RecyclerView.ViewHolder holder = telaAtiva() && posicao >= 0
                    && mostrarConversadas == duvida.isConversada()
                    ? recyclerViewMinhasDuvidas.findViewHolderForAdapterPosition(posicao) : null;
            if (holder == null) {
                finalizarSaida(id, exclusao, sucesso);
                return;
            }

            animacoesEmCurso++;
            Runnable concluir = () -> {
                if (getView() != origem || saidas.get(id) != saida) return;
                animacoesEmCurso--;
                finalizarSaida(id, exclusao, sucesso);
            };
            if (exclusao) DuvidaItemAnimator.animarExclusao(holder.itemView, concluir);
            else DuvidaItemAnimator.animarConclusao(holder.itemView, concluir);
        }).addOnFailureListener(erro -> {
            if (getView() != origem || saidas.get(id) != saida) return;
            saidas.remove(id);
            if (telaAtiva()) {
                atualizarFiltro();
                restaurarEstadoDoCard(id);
                mostrarErro(exclusao ? R.string.duvida_erro_excluir : R.string.erro_gravar_duvida);
            }
        });
    }

    private void finalizarSaida(String id, boolean exclusao, Runnable sucesso) {
        saidas.remove(id);
        for (int i = 0; i < duvidaList.size(); i++) {
            Duvida atual = duvidaList.get(i);
            if (!id.equals(atual.getId())) continue;
            if (exclusao) duvidaList.remove(i);
            else duvidaList.set(i, new Duvida(id, atual.getCategoria(), atual.getDescricao(),
                    atual.getDataCriacao(), true));
            break;
        }
        if (getView() != null && uid.equals(auth.obterUidAtual())) {
            atualizarContadores();
            atualizarFiltro();
            sucesso.run();
        }
    }

    private int posicaoVisivel(String id) {
        for (int i = 0; i < duvidasVisiveis.size(); i++) {
            if (id.equals(duvidasVisiveis.get(i).getId())) return i;
        }
        return RecyclerView.NO_POSITION;
    }

    private void restaurarEstadoDoCard(String id) {
        int posicao = posicaoVisivel(id);
        if (posicao != RecyclerView.NO_POSITION) {
            duvidasAdapater.notifyItemChanged(posicao);
        }
    }

    private static final class Saida {
        final Duvida original;
        final int posicao;

        Saida(Duvida original, int posicao) {
            this.original = original;
            this.posicao = posicao;
        }
    }

    private void inicializarEventos() {
        btnNewQuestion.setOnClickListener(v -> {
            if (telaAtiva()) {
                final View origem = getView();
                RegisterDuvidaDialog.show(requireActivity(), duvida -> {
                    if (getView() == origem) salvarDuvida(duvida);
                });
            }
        });
    }

    private void salvarDuvida(Duvida duvida) {
        if (!telaAtiva()) return;
        acompanharGravacao(duvidaRepository.salvar(duvida), R.string.duvida_salva,
                R.string.erro_gravar_duvida);
    }

    private void editarDuvida(Duvida duvida) {
        if (!telaAtiva() || saidas.containsKey(duvida.getId())) return;
        final View origem = requireView();
        RegisterDuvidaDialog.show(requireActivity(), duvida, atualizada -> {
            if (telaAtiva() && getView() == origem) {
                acompanharGravacao(duvidaRepository.atualizarConteudo(atualizada),
                        R.string.duvida_atualizada, R.string.erro_gravar_duvida);
            }
        });
    }

    private void confirmarExclusao(Duvida duvida) {
        if (!telaAtiva() || saidas.containsKey(duvida.getId())) return;
        final View origem = requireView();
        AlertDialog confirmacao = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.duvida_excluir)
                .setMessage(R.string.duvida_excluir_confirmacao)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.duvida_excluir_confirmar, (dialog, acao) -> {
                    if (telaAtiva() && getView() == origem) {
                        executarSaida(duvida, true, () -> {
                            if (telaAtiva()) {
                                Snackbar.make(origem, R.string.duvida_excluida, Snackbar.LENGTH_SHORT)
                                        .setAnchorView(btnNewQuestion).show();
                            }
                        });
                    }
                })
                .show();
        confirmacao.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(requireContext(), R.color.color_error));
    }

    private void acompanharGravacao(Task<Void> tarefa, int sucesso, int falha) {
        final View origem = requireView();
        tarefa.addOnSuccessListener(ignorado -> {
            if (telaAtiva() && getView() == origem) {
                Snackbar.make(origem, sucesso, Snackbar.LENGTH_SHORT)
                        .setAnchorView(btnNewQuestion)
                        .show();
            }
        }).addOnFailureListener(erro -> {
            if (telaAtiva() && getView() == origem) mostrarErro(falha);
        });
    }

    private boolean telaAtiva() {
        return visivel && isAdded() && getView() != null
                && duvidasAdapater != null && uid != null
                && uid.equals(auth.obterUidAtual());
    }

    private void mostrarErro(int mensagem) {
        if (telaAtiva()) Toast.makeText(requireContext(), mensagem, Toast.LENGTH_LONG).show();
    }

    private void inicializarRecyclerView() {
        recyclerViewMinhasDuvidas.setLayoutManager(new LinearLayoutManager(requireContext()));
        DefaultItemAnimator animator = new DefaultItemAnimator();
        animator.setAddDuration(250);
        animator.setRemoveDuration(0);
        animator.setMoveDuration(250);
        animator.setChangeDuration(200);
        animator.setSupportsChangeAnimations(false);
        recyclerViewMinhasDuvidas.setItemAnimator(animator);
        duvidasAdapater = new DuvidasRecyclerViewAdapater(requireActivity(),
                this, this::editarDuvida, this::confirmarExclusao);
        recyclerViewMinhasDuvidas.setAdapter(duvidasAdapater);
    }

    private void inicializarViews(View view) {
        View btnVoltar = view.findViewById(R.id.btnBack);
        if (btnVoltar != null) btnVoltar.setVisibility(View.GONE);
        recyclerViewMinhasDuvidas = view.findViewById(R.id.recyclerDuvida);
        txtDiscussedCount = view.findViewById(R.id.txtDiscussedCount);
        txtPendingCount = view.findViewById(R.id.txtPendingCount);
        btnNewQuestion = view.findViewById(R.id.btnNewQuestion);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putBoolean(ESTADO_CONVERSADAS, mostrarConversadas);
        super.onSaveInstanceState(outState);
    }

    private void selecionarFiltro(boolean conversadas) {
        if (mostrarConversadas == conversadas) return;
        mostrarConversadas = conversadas;
        atualizarFiltro();
        if (animacoesEmCurso == 0) recyclerViewMinhasDuvidas.scrollToPosition(0);
    }

    private void atualizarFiltro() {
        if (animacoesEmCurso != 0) return;
        View view = requireView();
        view.findViewById(R.id.filtroPendentes).setSelected(!mostrarConversadas);
        view.findViewById(R.id.filtroConversadas).setSelected(mostrarConversadas);
        duvidasVisiveis.clear();
        for (Duvida duvida : duvidaList) {
            Saida saida = saidas.get(duvida.getId());
            Duvida exibida = saida == null ? duvida : saida.original;
            if (exibida.isConversada() == mostrarConversadas) {
                duvidasVisiveis.add(exibida);
            }
        }
        for (Map.Entry<String, Saida> entrada : saidas.entrySet()) {
            Saida saida = entrada.getValue();
            if (saida.posicao >= 0 && saida.original.isConversada() == mostrarConversadas
                    && posicaoVisivel(entrada.getKey()) == RecyclerView.NO_POSITION) {
                duvidasVisiveis.add(Math.min(saida.posicao, duvidasVisiveis.size()), saida.original);
            }
        }
        duvidasAdapater.atualizar(duvidasVisiveis);
        atualizarEstadoLista();
    }

    private void atualizarEstadoLista() {
        View view = requireView();
        boolean vazio = duvidasVisiveis.isEmpty();
        view.findViewById(R.id.estadoListaDuvidas).setVisibility(vazio ? View.VISIBLE : View.GONE);
        if (!vazio) return;

        view.findViewById(R.id.progressoDuvidas).setVisibility(carregando ? View.VISIBLE : View.GONE);
        ImageView icone = view.findViewById(R.id.iconeEstadoDuvidas);
        icone.setVisibility(!carregando && !falhaCarregamento ? View.VISIBLE : View.GONE);
        icone.setImageResource(mostrarConversadas ? R.drawable.ic_discussed : R.drawable.ic_duvidas);
        TextView titulo = view.findViewById(R.id.tituloEstadoDuvidas);
        TextView descricao = view.findViewById(R.id.descricaoEstadoDuvidas);

        if (carregando || falhaCarregamento) {
            titulo.setText(carregando ? R.string.duvida_carregando : R.string.erro_carregar_duvidas);
            descricao.setVisibility(View.GONE);
        } else {
            titulo.setText(mostrarConversadas ? R.string.duvida_vazio_conversadas : R.string.duvida_vazio_pendentes);
            descricao.setText(mostrarConversadas ? R.string.duvida_vazio_conversadas_ajuda : R.string.duvida_vazio_pendentes_ajuda);
            descricao.setVisibility(View.VISIBLE);
        }
    }

    private void atualizarContadores() {
        int conversadas = 0;
        int pendentes = 0;
        for (Duvida duvida : duvidaList) {
            if (duvida.isConversada()) conversadas++;
            else pendentes++;
        }
        txtDiscussedCount.setText(String.valueOf(conversadas));
        txtPendingCount.setText(String.valueOf(pendentes));
    }
}
