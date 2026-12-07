package com.example.autocuidado.ui.register.fragments;

import android.app.DatePickerDialog;
import android.content.Context;

import com.example.autocuidado.R;

import java.time.LocalDate;
import java.util.Calendar;

public final class DatePickerDialogFactory {

    private DatePickerDialogFactory() {}

    public static DatePickerDialog create(
            Context context,
            LocalDate dataInicial,
            DatePickerDialog.OnDateSetListener onDateSet
    ) {
        DatePickerDialog dialog = new DatePickerDialog(
                context,
                R.style.LastMenstrualPeriodDialog,
                onDateSet,
                dataInicial.getYear(),
                dataInicial.getMonthValue() - 1,
                dataInicial.getDayOfMonth()
        );

        dialog.getDatePicker().setMaxDate(Calendar.getInstance().getTimeInMillis());
        return dialog;
    }
}