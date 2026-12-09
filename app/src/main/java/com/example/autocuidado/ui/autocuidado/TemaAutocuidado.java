package com.example.autocuidado.ui.autocuidado;

import androidx.annotation.ColorRes;
import androidx.annotation.StringRes;

import com.example.autocuidado.R;

enum TemaAutocuidado {
    SAUDE_MENTAL(R.string.autocuidado_saude_mental, R.string.autocuidado_saude_mental_resumo,
            R.string.autocuidado_saude_mental_conteudo, R.color.color_autocuidado_mental),
    ALIMENTACAO_SAUDAVEL(R.string.autocuidado_alimentacao, R.string.autocuidado_alimentacao_resumo,
            R.string.autocuidado_alimentacao_conteudo, R.color.color_autocuidado_alimentacao),
    ATIVIDADE_FISICA(R.string.autocuidado_atividade, R.string.autocuidado_atividade_resumo,
            R.string.autocuidado_atividade_conteudo, R.color.color_autocuidado_atividade);

    @StringRes final int titulo;
    @StringRes final int descricao;
    @StringRes final int conteudo;
    @ColorRes final int cor;

    TemaAutocuidado(@StringRes int titulo, @StringRes int descricao, @StringRes int conteudo, @ColorRes int cor) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.conteudo = conteudo;
        this.cor = cor;
    }
}
