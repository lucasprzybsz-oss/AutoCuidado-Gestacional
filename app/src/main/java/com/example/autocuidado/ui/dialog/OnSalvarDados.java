package com.example.autocuidado.ui.dialog;

import com.example.autocuidado.model.Duvida;

@FunctionalInterface
public interface OnSalvarDados<T> {

    void onSalvar(T dados);

}
