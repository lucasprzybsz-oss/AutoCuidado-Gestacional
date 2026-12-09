package com.example.autocuidado.ui.autocuidado;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.example.autocuidado.R;

enum TemaAutocuidado {
    SAUDE_MENTAL(R.string.autocuidado_saude_mental, R.string.autocuidado_saude_mental_resumo,
            R.color.color_autocuidado_mental),
    ALIMENTACAO_SAUDAVEL(R.string.autocuidado_alimentacao, R.string.autocuidado_alimentacao_resumo,
            R.color.color_autocuidado_alimentacao),
    ATIVIDADE_FISICA(R.string.autocuidado_atividade, R.string.autocuidado_atividade_resumo,
            R.color.color_autocuidado_atividade);

    @StringRes final int titulo;
    @StringRes final int descricao;
    @ColorRes final int cor;

    TemaAutocuidado(@StringRes int titulo, @StringRes int descricao, @ColorRes int cor) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.cor = cor;
    }
}
