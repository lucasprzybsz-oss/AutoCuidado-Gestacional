package com.example.autocuidado.ui.dialog;

import android.content.Context;
import android.text.InputType;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.example.autocuidado.R;
import com.example.autocuidado.helpers.ValidadorCadastro;
import com.example.autocuidado.model.RegistroPeso;

import java.time.LocalDate;

public final class RegisterPesoDialog {
    private RegisterPesoDialog() {}

    public static void show(Context context, OnSalvarDados<RegistroPeso> callback) {
        EditText entrada = new EditText(context);
        entrada.setHint(R.string.peso_em_kg);
        entrada.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(R.string.dashboard_register_weight)
                .setView(entrada)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.peso_salvar, null)
                .create();
        dialog.setOnShowListener(ignorado ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                    double peso;
                    try {
                        peso = Double.parseDouble(entrada.getText().toString().trim()
                                .replace(',', '.'));
                    } catch (NumberFormatException erro) {
                        entrada.setError(context.getString(R.string.peso_invalido));
                        return;
                    }
                    if (!ValidadorCadastro.valorPositivo(peso)) {
                        entrada.setError(context.getString(R.string.peso_invalido));
                        return;
                    }
                    callback.onSalvar(new RegistroPeso(LocalDate.now(), peso));
                    dialog.dismiss();
                }));
        dialog.show();
    }
}
