package com.example.autocuidado.ui;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autocuidado.R;
import com.example.autocuidado.firebase.FirebaseAuthService;
import com.example.autocuidado.firebase.FirebaseDuvidaRepository;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.ui.dialog.RegisterDuvidaDialog;
import com.example.autocuidado.ui.recyclerview.DuvidasRecyclerViewAdapater;
import com.example.autocuidado.ui.recyclerview.OnDuvidaEstadoAlteradoListener;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class TelaMinhasDuvidas extends AppCompatActivity
        implements OnDuvidaEstadoAlteradoListener {

    private final List<Duvida> duvidaList = new ArrayList<>();
    private TextView txtDiscussedCount, txtPendingCount;
    private MaterialButton btnNewQuestion;
    private ImageView btnVoltar;

    private RecyclerView recyclerViewMinhasDuvidas;

    private FirebaseDuvidaRepository duvidaRepository;
    private ListenerRegistration observacao;
    private DuvidasRecyclerViewAdapater duvidasAdapater;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_minhas_duvidas);
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );
                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                }
        );

        String uid = new FirebaseAuthService().obterUidAtual();
        if (uid == null) {
            finish();
            return;
        }
        duvidaRepository = new FirebaseDuvidaRepository(uid);
        inicializarViews();

        inicializarRecyclerView();
        atualizarContadores();
        inicializarEventos();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (duvidaRepository != null) {
            observacao = duvidaRepository.observar(duvidas -> {
                duvidaList.clear();
                duvidaList.addAll(duvidas);
                duvidasAdapater.notifyDataSetChanged();
                atualizarContadores();
            }, erro -> mostrarErro(R.string.erro_carregar_duvidas));
        }
    }

    @Override
    protected void onStop() {
        if (observacao != null) {
            observacao.remove();
            observacao = null;
        }
        super.onStop();
    }

    @Override
    public void onEstadoAlterado(Duvida duvida, boolean conversada) {
        duvidaRepository.atualizarEstado(duvida.getId(), conversada)
                .addOnFailureListener(this, erro -> {
                    duvidasAdapater.notifyDataSetChanged();
                    mostrarErro(R.string.erro_gravar_duvida);
                });
    }

    private void inicializarEventos() {

        btnNewQuestion.setOnClickListener(v ->
                RegisterDuvidaDialog.show(
                        this,
                        this::salvarDuvida
                )
        );

        btnVoltar.setOnClickListener(v -> finish());
    }

    private void salvarDuvida(Duvida duvida) {
        duvidaRepository.salvar(duvida)
                .addOnFailureListener(this, erro -> mostrarErro(R.string.erro_gravar_duvida));
    }

    private void mostrarErro(int mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show();
    }

    private void inicializarRecyclerView(){
        recyclerViewMinhasDuvidas.setLayoutManager(new LinearLayoutManager(this));
        duvidasAdapater = new DuvidasRecyclerViewAdapater(duvidaList, this, this);
        recyclerViewMinhasDuvidas.setAdapter(duvidasAdapater);
    }
    private void inicializarViews() {
        btnVoltar = findViewById(R.id.btnBack);
        recyclerViewMinhasDuvidas = findViewById(R.id.recyclerDuvida);
        txtDiscussedCount = findViewById(R.id.txtDiscussedCount);
        txtPendingCount = findViewById(R.id.txtPendingCount);
        btnNewQuestion = findViewById(R.id.btnNewQuestion);
    }
    private void atualizarContadores() {
        int conversadas = 0;
        int pendentes = 0;

        for (Duvida duvida : duvidaList) {
            if (duvida.isConversada()) {
                conversadas++;
            } else {
                pendentes++;
            }
        }
        txtDiscussedCount.setText(String.valueOf(conversadas));
        txtPendingCount.setText(String.valueOf(pendentes));
    }
}
