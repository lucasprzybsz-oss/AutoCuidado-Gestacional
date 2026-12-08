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
import java.time.format.DateTimeFormatter;

public class PersonalFragment extends Fragment implements RegisterStep {

    private static final String BIRTH_DATE_KEY = "birthDate";
    private static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private EditText edtNomeCompleto;
    private Button btnDataNascimento;
    private RegisterViewModel registerViewModel;
    private LocalDate dataNascimento;

    public PersonalFragment() {
        super(R.layout.fragment_personal);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        edtNomeCompleto = view.findViewById(R.id.edtNomeCompleto);
        btnDataNascimento = view.findViewById(R.id.dataNascimento);
        registerViewModel = new ViewModelProvider(requireActivity())
                .get(RegisterViewModel.class);

        edtNomeCompleto.setText(registerViewModel.getFullName());
        String dataSalva = savedInstanceState == null ? null
                : savedInstanceState.getString(BIRTH_DATE_KEY);
        if (dataSalva == null) {
            dataSalva = registerViewModel.getBirthDate();
        }
        if (dataSalva != null) {
            dataNascimento = LocalDate.parse(dataSalva);
        }

        if (dataNascimento != null) {
            btnDataNascimento.setText(dataNascimento.format(DISPLAY_DATE));
        }

        btnDataNascimento.setOnClickListener(v -> mostrarSeletorDeData());
    }

    private void mostrarSeletorDeData() {
        LocalDate dataInicial = dataNascimento == null
                ? LocalDate.now()
                : dataNascimento;

        DatePickerDialogFactory.create(
                requireContext(),
                dataInicial,
                (picker, year, month, day) -> {
                    dataNascimento = LocalDate.of(year, month + 1, day);
                    btnDataNascimento.setText(dataNascimento.format(DISPLAY_DATE));
                    btnDataNascimento.setError(null);
                }
        ).show();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (dataNascimento != null) {
            outState.putString(BIRTH_DATE_KEY, dataNascimento.toString());
        }
    }

    @Override
    public boolean onNext() {
        String nomeCompleto = edtNomeCompleto.getText().toString().trim();

        if (!ValidadorCadastro.preenchido(nomeCompleto)) {
            edtNomeCompleto.setError("Informe seu nome completo");
            edtNomeCompleto.requestFocus();
            return false;
        }

        if (!ValidadorCadastro.dataAteHoje(dataNascimento)) {
            btnDataNascimento.setError("Selecione uma data de nascimento válida");
            return false;
        }

        registerViewModel.setPersonalData(nomeCompleto, dataNascimento.toString());
        return true;
    }

    @Override
    public boolean onBack() {
        return true;
    }
}
