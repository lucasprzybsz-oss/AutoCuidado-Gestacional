package com.example.autocuidado.ui.register.fragments;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.register.RegisterStep;
import com.example.autocuidado.ui.register.RegisterViewModel;

public class AccountFragment extends Fragment implements RegisterStep {

    private EditText edtEmail;
    private EditText edtPassword;
    private RegisterViewModel registerViewModel;

    public AccountFragment() {
        super(R.layout.fragment_account);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        registerViewModel = new ViewModelProvider(requireActivity()).get(RegisterViewModel.class);
        edtEmail = view.findViewById(R.id.edtEmail);
        edtPassword = view.findViewById(R.id.edtPassword);
    }

    @Override
    public boolean onNext() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Informe um e-mail válido");
            return false;
        }
        if (password.length() < 6) {
            edtPassword.setError("Informe pelo menos 6 caracteres");
            return false;
        }

        registerViewModel.setAccount(email, password);
        return true;
    }

    @Override
    public boolean onBack() {
        return false;
    }
}
