package com.example.autocuidado.ui;

import android.os.Bundle;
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
import com.example.autocuidado.model.Duvida;
import com.example.autocuidado.ui.recyclerview.DuvidasRecyclerViewAdapater;
import com.example.autocuidado.ui.recyclerview.OnDuvidaEstadoAlteradoListener;

import java.util.ArrayList;
import java.util.List;

public class TelaMinhasDuvidas extends AppCompatActivity
        implements OnDuvidaEstadoAlteradoListener {

    private final List<Duvida> duvidaList = new ArrayList<>();

    private TextView txtDiscussedCount;
    private TextView txtPendingCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_minhas_duvidas);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView btnVoltar = findViewById(R.id.btnBack);
        RecyclerView recyclerViewMinhasDuvidas = findViewById(R.id.recyclerDuvida);
        txtDiscussedCount = findViewById(R.id.txtDiscussedCount);
        txtPendingCount = findViewById(R.id.txtPendingCount);

        btnVoltar.setOnClickListener(view -> finish());

        duvidaList.add(new Duvida(
                "1", "Alimentação", "Posso tomar café durante a gestação?",
                "25/11/2026", false));
        duvidaList.add(new Duvida(
                "2", "Atividade física", "Posso continuar fazendo caminhadas?",
                "26/11/2026", true));
        duvidaList.add(new Duvida(
                "3", "Pré-natal", "Quais exames devo levar à próxima consulta?",
                "27/11/2026", false));
        duvidaList.add(new Duvida(
                "4", "Sono", "Qual posição é mais confortável para dormir?",
                "27/11/2026", true));

        recyclerViewMinhasDuvidas.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewMinhasDuvidas.setAdapter(
                new DuvidasRecyclerViewAdapater(duvidaList, this, this));

        atualizarResumo();
    }

    @Override
    public void onEstadoAlterado(Duvida duvida, boolean conversada) {
        duvida.setConversada(conversada);
        atualizarResumo();
    }

    private void atualizarResumo() {
        int conversadas = 0;

        for (Duvida duvida : duvidaList) {
            if (duvida.isConversada()) {
                conversadas++;
            }
        }

        int pendentes = duvidaList.size() - conversadas;
        txtDiscussedCount.setText(String.valueOf(conversadas));
        txtPendingCount.setText(String.valueOf(pendentes));
    }
}