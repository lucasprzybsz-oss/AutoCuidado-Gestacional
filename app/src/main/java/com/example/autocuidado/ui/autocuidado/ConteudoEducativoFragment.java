package com.example.autocuidado.ui.autocuidado;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.example.autocuidado.R;
import com.google.android.material.card.MaterialCardView;

public class ConteudoEducativoFragment extends Fragment {
    static final String ARG_TEMA = "tema";

    public ConteudoEducativoFragment() {
        super(R.layout.fragment_conteudo_educativo);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TemaAutocuidado tema = TemaAutocuidado.valueOf(requireArguments().getString(ARG_TEMA));

        MaterialCardView cabecalho = view.findViewById(R.id.cabecalhoConteudoEducativo);
        TextView titulo = view.findViewById(R.id.tituloConteudoEducativo);
        TextView descricao = view.findViewById(R.id.descricaoConteudoEducativo);
        TextView abertura = view.findViewById(R.id.textoConteudoEducativo);
        ImageView ilustracao = view.findViewById(R.id.ilustracaoConteudoEducativo);
        ViewGroup secoes = view.findViewById(R.id.secoesConteudoEducativo);

        cabecalho.setCardBackgroundColor(ContextCompat.getColor(requireContext(), tema.cor));
        titulo.setText(tema.titulo);
        descricao.setText(tema.descricao);
        abertura.setText(tema.abertura);
        ilustracao.setImageResource(tema.ilustracao);
        getLayoutInflater().inflate(tema.secoes, secoes);

        TextView caderneta = view.findViewById(R.id.referenciaCaderneta);
        caderneta.setMovementMethod(LinkMovementMethod.getInstance());
        TextView guiaAtividade = view.findViewById(R.id.referenciaGuiaAtividade);
        if (tema == TemaAutocuidado.ATIVIDADE_FISICA) {
            guiaAtividade.setVisibility(View.VISIBLE);
            guiaAtividade.setMovementMethod(LinkMovementMethod.getInstance());
        }

        view.findViewById(R.id.voltarAutocuidado).setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp());
    }
}
