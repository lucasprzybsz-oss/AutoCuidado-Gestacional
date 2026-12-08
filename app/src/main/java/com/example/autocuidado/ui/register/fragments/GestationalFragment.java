package com.example.autocuidado.ui.register.fragments;

import com.example.autocuidado.validation.ValidadorCadastro;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.dialog.DatePickerDialogFactory;
import com.example.autocuidado.ui.register.RegisterStep;
import com.example.autocuidado.ui.register.RegisterViewModel;

import java.time.LocalDate;
import java.util.Locale;

public class GestationalFragment extends Fragment implements RegisterStep {

    private static final String DATE_KEY = "lastMenstrualPeriod";

    private EditText edtHeight;
    private Button btnLastMenstrualPeriod;
    private RegisterViewModel registerViewModel;
    private String lastMenstrualPeriod;

    public GestationalFragment() {
        super(R.layout.fragment_gestational);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        registerViewModel = new ViewModelProvider(requireActivity()).get(RegisterViewModel.class);
        edtHeight = view.findViewById(R.id.edtHeight);
        btnLastMenstrualPeriod = view.findViewById(R.id.btnLastMenstrualPeriod);

        if (registerViewModel.getHeightCm() > 0) {
            edtHeight.setText(Integer.toString(registerViewModel.getHeightCm()));
        }
        if (savedInstanceState != null) {
            lastMenstrualPeriod = savedInstanceState.getString(DATE_KEY);
        }
        if (lastMenstrualPeriod == null) {
            lastMenstrualPeriod = registerViewModel.getLastMenstrualPeriod();
        }
        if (lastMenstrualPeriod != null) {
            String[] date = lastMenstrualPeriod.split("-");
            btnLastMenstrualPeriod.setText(date[2] + "/" + date[1] + "/" + date[0]);
        }
        btnLastMenstrualPeriod.setOnClickListener(v -> showDatePicker());
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(DATE_KEY, lastMenstrualPeriod);
    }

    private void showDatePicker() {
        LocalDate dataInicial = lastMenstrualPeriod == null
                ? LocalDate.now()
                : LocalDate.parse(lastMenstrualPeriod);

        DatePickerDialogFactory.create(
                requireContext(),
                dataInicial,
                (datePicker, year, month, day) -> {
                    lastMenstrualPeriod = LocalDate.of(year, month + 1, day).toString();

                    btnLastMenstrualPeriod.setText(String.format(
                            Locale.ROOT, "%02d/%02d/%04d", day, month + 1, year));
                    btnLastMenstrualPeriod.setError(null);
                }
        ).show();
    }

    @Override
    public boolean onNext() {
        Integer heightCm = ValidadorCadastro.validarAlturaDigitada(edtHeight.getText().toString());
        if (heightCm == null) {
            edtHeight.setError("Informe uma altura válida em cm");
            return false;
        }
        if (!ValidadorCadastro.dataAteHoje(lastMenstrualPeriod)) {
            btnLastMenstrualPeriod.setError("Selecione a data da última menstruação");
            return false;
        }

        registerViewModel.setGestationalData(heightCm, lastMenstrualPeriod);
        return true;
    }

    @Override
    public boolean onBack() {
        return true;
    }
}
