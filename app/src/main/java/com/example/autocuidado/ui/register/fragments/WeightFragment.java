package com.example.autocuidado.ui.register.fragments;

import com.example.autocuidado.validation.ValidadorCadastro;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.register.RegisterStep;
import com.example.autocuidado.ui.register.RegisterViewModel;

public class WeightFragment extends Fragment implements RegisterStep {

    private EditText edtPrePregnancyWeight;
    private EditText edtCurrentWeight;
    private RegisterViewModel registerViewModel;

    public WeightFragment() {
        super(R.layout.fragment_weight);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        registerViewModel = new ViewModelProvider(requireActivity()).get(RegisterViewModel.class);
        edtPrePregnancyWeight = view.findViewById(R.id.edtPrePregnancyWeight);
        edtCurrentWeight = view.findViewById(R.id.edtCurrentWeight);
        if (registerViewModel.getPrePregnancyWeightKg() > 0) {
            edtPrePregnancyWeight.setText(Double.toString(registerViewModel.getPrePregnancyWeightKg()));
            edtCurrentWeight.setText(Double.toString(registerViewModel.getCurrentWeightKg()));
        }
    }

    @Override
    public boolean onNext() {
        Double prePregnancyWeight = readWeight(edtPrePregnancyWeight);
        Double currentWeight = readWeight(edtCurrentWeight);
        if (prePregnancyWeight == null || currentWeight == null) {
            return false;
        }

        registerViewModel.setWeights(prePregnancyWeight, currentWeight);
        return true;
    }

    private Double readWeight(EditText field) {
        Double peso = ValidadorCadastro.validarPesoDigitado(field.getText().toString());
        if (peso != null) {
            return peso;
        }

        field.setError("Informe um peso válido em kg");
        return null;
    }

    @Override
    public boolean onBack() {
        return true;
    }
}
