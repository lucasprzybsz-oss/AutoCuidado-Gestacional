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

public class TelaInicialActivity extends AppCompatActivity {

    private CardView cardMinhasDuvidas;
    private Intent telaMinhasDuvidas;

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

        cardMinhasDuvidas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                telaMinhasDuvidas = new Intent(TelaInicialActivity.this, TelaMinhasDuvidas.class);
                startActivity(telaMinhasDuvidas);
            }
        });





    }



    private void setupLink(int viewId, String screenName) {
        TextView link = findViewById(viewId);
        link.setPaintFlags(link.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        link.setFocusable(true);
        link.setOnClickListener(view -> showPendingScreen(screenName));
    }

    private void showPendingScreen(String screenName) {
        Toast.makeText(this, screenName + " em breve", Toast.LENGTH_SHORT).show();
    }
}
