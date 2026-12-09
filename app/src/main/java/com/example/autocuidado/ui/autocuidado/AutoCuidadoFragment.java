package com.example.autocuidado.ui.autocuidado;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.autocuidado.R;
import com.google.android.material.card.MaterialCardView;

public class AutoCuidadoFragment extends Fragment {
    public AutoCuidadoFragment() {
        super(R.layout.fragment_autocuidado);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ViewGroup lista = view.findViewById(R.id.listaTemasAutocuidado);
        LayoutInflater inflater = getLayoutInflater();
        NavController navegacao = NavHostFragment.findNavController(this);

        for (TemaAutocuidado tema : TemaAutocuidado.values()) {
            MaterialCardView card = (MaterialCardView) inflater.inflate(
                    R.layout.component_autocuidado_tema, lista, false);
            TextView titulo = card.findViewById(R.id.tituloTemaAutocuidado);
            TextView descricao = card.findViewById(R.id.descricaoTemaAutocuidado);
            titulo.setText(tema.titulo);
            descricao.setText(tema.descricao);
            card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), tema.cor));
            card.setOnClickListener(v -> {
                if (navegacao.getCurrentDestination() == null
                        || navegacao.getCurrentDestination().getId() != R.id.autocuidadoTemasFragment) return;
                Bundle argumentos = new Bundle();
                argumentos.putString(ConteudoEducativoFragment.ARG_TEMA, tema.name());
                navegacao.navigate(R.id.acaoAbrirConteudoEducativo, argumentos);
            });
            lista.addView(card);
        }
    }
}
