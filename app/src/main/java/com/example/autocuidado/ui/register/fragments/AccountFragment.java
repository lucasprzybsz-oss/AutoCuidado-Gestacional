package com.example.autocuidado.ui.register.fragments;

import com.example.autocuidado.validation.ValidadorCadastro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.text.Editable;
import android.text.TextWatcher;
import androidx.core.content.ContextCompat;
import com.google.android.material.textfield.TextInputLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.auth.LoginActivity;
import com.example.autocuidado.ui.register.RegisterStep;
import com.example.autocuidado.ui.register.RegisterViewModel;

public class AccountFragment extends Fragment implements RegisterStep {

    private EditText edtEmail;
    private EditText edtPassword;
    private RegisterViewModel registerViewModel;
    private EditText edtConfirmPassword;
    private TextInputLayout emailLayout, passwordLayout, confirmLayout;
    private TextView txtPasswordRule;

    public AccountFragment() {
        super(R.layout.fragment_account);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        registerViewModel = new ViewModelProvider(requireActivity()).get(RegisterViewModel.class);
        edtEmail = view.findViewById(R.id.edtEmail);
        edtPassword = view.findViewById(R.id.edtPassword);
        edtConfirmPassword = view.findViewById(R.id.edtConfirmPassword);
        emailLayout = view.findViewById(R.id.registerEmailLayout);
        passwordLayout = view.findViewById(R.id.registerPasswordLayout);
        confirmLayout = view.findViewById(R.id.registerConfirmLayout);
        txtPasswordRule = view.findViewById(R.id.txtPasswordRule);
        view.findViewById(R.id.txtLogin).setOnClickListener(v -> {
            Intent login = new Intent(requireContext(), LoginActivity.class);
            login.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(login);
            requireActivity().finish();
        });
        edtEmail.setText(registerViewModel.getEmail());
        edtPassword.setSaveEnabled(false);
        edtPassword.setText(registerViewModel.getPassword());
        // A confirmação não é persistida; uma senha já validada pode ser restaurada
        // enquanto o mesmo ViewModel estiver vivo.
        edtConfirmPassword.setText(registerViewModel.getPassword());
        watch(edtEmail, () -> emailLayout.setError(null));
        watch(edtPassword, () -> {
            passwordLayout.setError(null);
            confirmLayout.setError(null);
            updatePasswordRule();
        });
        watch(edtConfirmPassword, () -> confirmLayout.setError(null));
        updatePasswordRule();
    }

    private void watch(EditText field, Runnable callback) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                callback.run();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void updatePasswordRule() {
        boolean valid = ValidadorCadastro.senhaValida(edtPassword.getText().toString());
        txtPasswordRule.setText(valid ? R.string.register_ihc_password_rule_ok
                : R.string.register_ihc_password_rule);
        txtPasswordRule.setTextColor(ContextCompat.getColor(requireContext(),
                valid ? R.color.color_success : R.color.color_text_secondary));
    }

    @Override
    public boolean onNext() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString();

        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);
        if (!ValidadorCadastro.emailValido(email)) {
            emailLayout.setError(getString(R.string.register_ihc_email_error));
            edtEmail.requestFocus();
            return false;
        }
        if (!ValidadorCadastro.senhaValida(password)) {
            passwordLayout.setError(getString(R.string.register_ihc_password_error));
            edtPassword.requestFocus();
            return false;
        }

        if (!password.equals(edtConfirmPassword.getText().toString())) {
            confirmLayout.setError(getString(R.string.register_ihc_confirm_error));
            edtConfirmPassword.requestFocus();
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
