package com.example.autocuidado.ui.recyclerview;

import com.example.autocuidado.model.Duvida;

public interface OnDuvidaEstadoAlteradoListener {
    void onEstadoAlterado(Duvida duvida, boolean conversada);
}