package com.example.autocuidado.ui.dialog;

import android.app.Dialog;
import android.content.Context;

import com.example.autocuidado.R;
import com.example.autocuidado.model.Duvida;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class RegisterPesoDialog {

    public static void show(
            Context context,
            OnSalvarDados<Duvida> callback
    ) {
        Dialog dialog = BottomDialogFactory.create(
                context,
                R.layout.bottom_sheet_nova_duvida
        );
        dialog.show();
    }
}
