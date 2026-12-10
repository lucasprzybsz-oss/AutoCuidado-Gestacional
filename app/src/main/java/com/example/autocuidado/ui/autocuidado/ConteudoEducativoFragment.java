package com.example.autocuidado.ui.autocuidado;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.autocuidado.R;

public class ConteudoEducativoFragment extends Fragment {
    static final String ARG_TEMA = "tema";

    public ConteudoEducativoFragment() {
        super(R.layout.fragment_conteudo_educativo);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TemaAutocuidado tema = TemaAutocuidado.valueOf(requireArguments().getString(ARG_TEMA));
        TextView titulo = view.findViewById(R.id.tituloConteudoEducativo);
        TextView descricao = view.findViewById(R.id.descricaoConteudoEducativo);
        TextView conteudo = view.findViewById(R.id.textoConteudoEducativo);
        titulo.setText(tema.titulo);
        descricao.setText(tema.descricao);
        if (conteudo != null) {
            conteudo.setText(getText(tema.conteudo));
        }
        view.findViewById(R.id.voltarAutocuidado).setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp());
    }
}
