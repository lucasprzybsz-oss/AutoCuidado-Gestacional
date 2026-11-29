package com.example.autocuidado.ui;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autocuidado.R;
import com.example.autocuidado.implementation.SharedPreferencesDuvidaImpl;
import com.example.autocuidado.interfaces.DuvidaRepository;
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.ui.recyclerview.DuvidasRecyclerViewAdapater;
import com.example.autocuidado.ui.recyclerview.OnDuvidaEstadoAlteradoListener;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.List;

public class TelaMinhasDuvidas extends AppCompatActivity
        implements OnDuvidaEstadoAlteradoListener {

    private interface OnDuvidaSalva {
        void onSalvar(Duvida duvida);
    }

    private final List<Duvida> duvidaList = new ArrayList<>();
    private TextView txtDiscussedCount, txtPendingCount;
    private MaterialButton btnNewQuestion;
    private ImageView btnVoltar;

    private RecyclerView recyclerViewMinhasDuvidas;

    private DuvidaRepository duvidaRepository;
    private DuvidasRecyclerViewAdapater duvidasAdapater;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_minhas_duvidas);
        inicializarViews();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        duvidaList.addAll(duvidaRepository.listar());
        inicializarRecyclerView();
        atualizarContadores();

        btnNewQuestion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBottomDialog(duvida -> {
                    duvidaRepository.salvar(duvida);

                    int posicao = duvidaList.size();
                    duvidaList.add(duvida);
                    duvidasAdapater.notifyItemInserted(posicao);

                    atualizarContadores();
                });
            }
        });

        btnVoltar.setOnClickListener(view -> finish());

    }

    @Override
    public void onEstadoAlterado(Duvida duvida, boolean conversada) {
        duvida.setConversada(conversada);
        duvidaRepository.atualizar(duvida);
        atualizarContadores();
    }

    private void inicializarRecyclerView(){
        recyclerViewMinhasDuvidas.setLayoutManager(new LinearLayoutManager(this));
        duvidasAdapater = new DuvidasRecyclerViewAdapater(duvidaList, this, this);
        recyclerViewMinhasDuvidas.setAdapter(duvidasAdapater);
    }

    private void inicializarViews() {
        duvidaRepository = new SharedPreferencesDuvidaImpl(this);
        btnVoltar = findViewById(R.id.btnBack);
        recyclerViewMinhasDuvidas = findViewById(R.id.recyclerDuvida);
        txtDiscussedCount = findViewById(R.id.txtDiscussedCount);
        txtPendingCount = findViewById(R.id.txtPendingCount);
        btnNewQuestion = findViewById(R.id.btnNewQuestion);
    }

    private void showBottomDialog(OnDuvidaSalva callback) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.bottom_sheet_nova_duvida);

        ImageButton btnClose = dialog.findViewById(R.id.btnClose);
        MaterialButton btnSave = dialog.findViewById(R.id.btnSaveQuestion);
        MaterialButton btnCancel = dialog.findViewById(R.id.btnCancel);
        MaterialAutoCompleteTextView tipoDuvida = dialog.findViewById(R.id.actCategory);
        EditText edtDescription = dialog.findViewById(R.id.edtDescription);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String categoria = tipoDuvida.getText().toString().trim();
            String descricao = edtDescription.getText().toString().trim();

            if (categoria.isEmpty()) {
                tipoDuvida.setError("Selecione uma categoria");
                tipoDuvida.requestFocus();
                return;
            }

            if (descricao.isEmpty()) {
                edtDescription.setError("Digite uma descrição");
                edtDescription.requestFocus();
                return;
            }

            String id = java.util.UUID.randomUUID().toString();
            String dataCriacao = new java.text.SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss", java.util.Locale.ROOT
            ).format(new java.util.Date());

            Duvida duvida = new Duvida(id, categoria, descricao, dataCriacao, false);
            callback.onSalvar(duvida);
            dialog.dismiss();
        });

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            window.setWindowAnimations(R.style.DialogAnimator);
        }

        dialog.show();

        if (window != null) {
            window.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }


    private void atualizarContadores() {
        int conversadas = 0;
        int pendentes = 0;

        for (Duvida duvida : duvidaRepository.listar()) {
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