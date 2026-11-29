package com.example.autocuidado.ui.register.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.register.RegisterStep;
import com.example.autocuidado.ui.register.RegisterViewModel;

import java.util.Calendar;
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

        if (savedInstanceState != null) {
            lastMenstrualPeriod = savedInstanceState.getString(DATE_KEY);
        }
        if (lastMenstrualPeriod != null) {
            String[] date = lastMenstrualPeriod.split("-");
            btnLastMenstrualPeriod.setText(date[2] + "/" + date[1] + "/" + date[0]);
        }
        btnLastMenstrualPeriod.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        int initialYear = today.get(Calendar.YEAR);
        int initialMonth = today.get(Calendar.MONTH);
        int initialDay = today.get(Calendar.DAY_OF_MONTH);

        if (lastMenstrualPeriod != null) {
            String[] date = lastMenstrualPeriod.split("-");
            initialYear = Integer.parseInt(date[0]);
            initialMonth = Integer.parseInt(date[1]) - 1;
            initialDay = Integer.parseInt(date[2]);
        }

        DatePickerDialog picker = new DatePickerDialog(
                requireContext(),
                R.style.LastMenstrualPeriodDialog,
                (datePicker, year, month, day) -> {
                    lastMenstrualPeriod = String.format(
                            Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day);
                    btnLastMenstrualPeriod.setText(String.format(
                            Locale.ROOT, "%02d/%02d/%04d", day, month + 1, year));
                    btnLastMenstrualPeriod.setError(null);
                },
                initialYear,
                initialMonth,
                initialDay
        );

        picker.getDatePicker().setMaxDate(today.getTimeInMillis());
        picker.show();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(DATE_KEY, lastMenstrualPeriod);
    }

    @Override
    public boolean onNext() {
        int heightCm;
        try {
            heightCm = Integer.parseInt(edtHeight.getText().toString().trim());
        } catch (NumberFormatException exception) {
            heightCm = 0;
        }
        if (heightCm <= 0) {
            edtHeight.setError("Informe uma altura válida em cm");
            return false;
        }
        if (lastMenstrualPeriod == null) {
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
