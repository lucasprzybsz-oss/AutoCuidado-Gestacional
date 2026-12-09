package com.example.autocuidado.ui.duvidas.service;

import android.app.Dialog;
import android.content.Context;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.dialog.BottomDialogFactory;
import com.example.autocuidado.ui.dialog.OnSalvarDados;
import com.example.autocuidado.model.Duvida;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public final class RegisterDuvidaDialog {

    private RegisterDuvidaDialog() {}

    public static void show(
            Context context,
            OnSalvarDados<Duvida> callback
    ) {
        show(context, null, callback);
    }

    public static void show(Context context, Duvida existente, OnSalvarDados<Duvida> callback) {
        Dialog dialog = BottomDialogFactory.create(
                context,
                R.layout.bottom_sheet_nova_duvida,
                R.id.folhaNovaDuvida,
                R.id.alcaNovaDuvida,
                R.id.conteudoNovaDuvida
        );

        ImageButton btnClose = dialog.findViewById(R.id.btnClose);
        MaterialButton btnSave = dialog.findViewById(R.id.btnSaveQuestion);
        MaterialButton btnCancel = dialog.findViewById(R.id.btnCancel);

        MaterialAutoCompleteTextView tipoDuvida = dialog.findViewById(R.id.actCategory);
        EditText edtDescription = dialog.findViewById(R.id.edtDescription);

        if (existente != null) {
            TextView titulo = dialog.findViewById(R.id.txtTitle);
            titulo.setText(R.string.duvida_editar);
            tipoDuvida.setText(existente.getCategoria(), false);
            edtDescription.setText(existente.getDescricao());
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {

            String categoria = tipoDuvida.getText().toString().trim();
            String descricao = edtDescription.getText().toString().trim();

            if (categoria.isEmpty()) {
                tipoDuvida.setError("Selecione uma categoria");
                tipoDuvida.requestFocus();
                return;
            }
            if (descricao.isEmpty()) {
                edtDescription.setError("Digite uma descrição");
                edtDescription.requestFocus();
                return;
            }

            if (existente != null) {
                callback.onSalvar(new Duvida(existente.getId(), categoria, descricao,
                        existente.getDataCriacao(), existente.isConversada()));
                dialog.dismiss();
                return;
            }

            String id = UUID.randomUUID().toString();

            String dataCriacao = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.ROOT
            ).format(new Date());

            Duvida duvida = new Duvida(
                    id,
                    categoria,
                    descricao,
                    dataCriacao,
                    false
            );

            callback.onSalvar(duvida);
            dialog.dismiss();
        });

        dialog.show();
    }
}
