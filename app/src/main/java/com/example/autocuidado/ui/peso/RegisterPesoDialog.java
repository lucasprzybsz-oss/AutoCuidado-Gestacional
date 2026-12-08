package com.example.autocuidado.ui.peso;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Context;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.autocuidado.R;
import com.example.autocuidado.validation.ValidadorCadastro;
import com.example.autocuidado.service.peso.PesoService;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.RegistroPeso;
import com.example.autocuidado.service.peso.PesoServiceImpl;
import com.example.autocuidado.ui.dialog.DatePickerDialogFactory;
import com.example.autocuidado.ui.dialog.BottomDialogFactory;
import com.example.autocuidado.ui.dialog.OnSalvarDados;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class RegisterPesoDialog {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private RegisterPesoDialog() {}

    public static void show(Context context, Gestante gestante, OnSalvarDados<RegistroPeso> callback) {
        new RegisterPesoDialog().abrir(context, gestante, callback);
    }

    private LocalDate dataSelecionada;
    private boolean outraDataConfirmada;
    private final PesoService pesoService = new PesoServiceImpl();

    private void abrir(Context context, Gestante gestante, OnSalvarDados<RegistroPeso> callback) {
        LocalDate hoje = LocalDate.now();
        if (!pesoService.validarDataRegistro(gestante, hoje)) {
            Toast.makeText(context, R.string.peso_data_dum_invalida, Toast.LENGTH_SHORT).show();
            return;
        }
        Dialog dialog = BottomDialogFactory.create(context, R.layout.bottom_dialog_registro_peso,
                R.id.folhaRegistroPeso, R.id.alcaRegistroPeso);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                    | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
        EditText entrada = dialog.findViewById(R.id.edtPesoRegistro);
        TextView data = dialog.findViewById(R.id.txtDataRegistroPeso);
        MaterialButtonToggleGroup opcoesData = dialog.findViewById(R.id.toggleDataRegistro);
        selecionarData(data, hoje);

        dialog.findViewById(R.id.btnPesoHoje).setOnClickListener(v -> {
            outraDataConfirmada = false;
            selecionarData(data, LocalDate.now());
        });
        dialog.findViewById(R.id.btnPesoOutraData).setOnClickListener(v -> {
            DatePickerDialog calendario = DatePickerDialogFactory.create(context, dataSelecionada,
                    (picker, ano, mes, dia) -> {
                        outraDataConfirmada = true;
                        selecionarData(data, LocalDate.of(ano, mes + 1, dia));
                    });
            calendario.setOnDismissListener(ignorado -> opcoesData.check(
                    outraDataConfirmada ? R.id.btnPesoOutraData : R.id.btnPesoHoje));
            configurarLimitesData(calendario, gestante.getDataUltimaMenstruacao(), LocalDate.now());
            calendario.show();
        });
        dialog.findViewById(R.id.btnClose).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btnCancelarRegistroPeso).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btnSalvarRegistroPeso).setOnClickListener(v -> {
            if (!pesoService.validarDataRegistro(gestante, dataSelecionada)) {
                Toast.makeText(context, R.string.peso_data_fora_gestacao, Toast.LENGTH_SHORT).show();
                return;
            }
            double peso;
            try {
                peso = Double.parseDouble(entrada.getText().toString().trim().replace(',', '.'));
            } catch (NumberFormatException erro) {
                entrada.setError(context.getString(R.string.peso_invalido));
                entrada.requestFocus();
                return;
            }
            if (!ValidadorCadastro.valorPositivo(peso)) {
                entrada.setError(context.getString(R.string.peso_invalido));
                entrada.requestFocus();
                return;
            }
            dialog.dismiss();
            callback.onSalvar(new RegistroPeso(dataSelecionada, peso));
        });
        dialog.show();
    }

    private static void configurarLimitesData(DatePickerDialog calendario, LocalDate dum, LocalDate hoje) {
        ZoneId zona = ZoneId.systemDefault();
        calendario.getDatePicker().setMinDate(dum.atStartOfDay(zona).toInstant().toEpochMilli());
        calendario.getDatePicker().setMaxDate(hoje.atStartOfDay(zona).toInstant().toEpochMilli());
    }

    private void selecionarData(TextView rotulo, LocalDate data) {
        dataSelecionada = data;
        rotulo.setText(rotulo.getContext().getString(R.string.peso_data_registro_format,
                data.format(FORMATO_DATA)));
    }
}
