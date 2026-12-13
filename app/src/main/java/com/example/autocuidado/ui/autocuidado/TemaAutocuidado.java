package com.example.autocuidado.ui.autocuidado;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.StringRes;

import com.example.autocuidado.R;

enum TemaAutocuidado {
    SAUDE_MENTAL(R.string.autocuidado_saude_mental, R.string.autocuidado_saude_mental_resumo,
            R.color.color_autocuidado_mental, R.drawable.ilustracao_autocuidado_mental,
            R.string.autocuidado_mental_abertura, R.layout.conteudo_autocuidado_mental),
    ALIMENTACAO_SAUDAVEL(R.string.autocuidado_alimentacao, R.string.autocuidado_alimentacao_resumo,
            R.color.color_autocuidado_alimentacao, R.drawable.ilustracao_autocuidado_alimentacao,
            R.string.autocuidado_alimentacao_abertura, R.layout.conteudo_autocuidado_alimentacao),
    ATIVIDADE_FISICA(R.string.autocuidado_atividade, R.string.autocuidado_atividade_resumo,
            R.color.color_autocuidado_atividade, R.drawable.ilustracao_autocuidado_atividade,
            R.string.autocuidado_atividade_abertura, R.layout.conteudo_autocuidado_atividade);

    @StringRes final int titulo;
    @StringRes final int descricao;
    @ColorRes final int cor;
    @DrawableRes final int ilustracao;
    @StringRes final int abertura;
    @LayoutRes final int secoes;

    TemaAutocuidado(@StringRes int titulo, @StringRes int descricao, @ColorRes int cor,
                   @DrawableRes int ilustracao, @StringRes int abertura, @LayoutRes int secoes) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.cor = cor;
        this.ilustracao = ilustracao;
        this.abertura = abertura;
        this.secoes = secoes;
    }
}
