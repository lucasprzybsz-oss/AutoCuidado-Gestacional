package com.example.autocuidado.ui;

import android.content.Intent;
import android.graphics.Paint;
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

import com.example.autocuidado.R;
import com.example.autocuidado.implementation.SharedPreferencesDuvidaImpl;
import com.example.autocuidado.interfaces.DuvidaRepository;

public class TelaInicialActivity extends AppCompatActivity {

    private CardView cardMinhasDuvidas;
    private Intent telaMinhasDuvidas;

    private DuvidaRepository duvidaRepository;
    private TextView txtDuvidasPendentes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tela_principal), (view, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        cardMinhasDuvidas = findViewById(R.id.cardMinhasDuvidas);

        duvidaRepository = new SharedPreferencesDuvidaImpl(this);
        txtDuvidasPendentes = findViewById(R.id.duvidasPendentes);
        int numDuvidasPendentes = duvidaRepository.contarPendentes();
        txtDuvidasPendentes.setText(numDuvidasPendentes + " Dúvidas pendentes");

        cardMinhasDuvidas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                telaMinhasDuvidas = new Intent(TelaInicialActivity.this, TelaMinhasDuvidas.class);
                startActivity(telaMinhasDuvidas);
            }
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        int pendentes = duvidaRepository.contarPendentes();
        txtDuvidasPendentes.setText(pendentes + " Dúvidas pendentes");
    }


}
