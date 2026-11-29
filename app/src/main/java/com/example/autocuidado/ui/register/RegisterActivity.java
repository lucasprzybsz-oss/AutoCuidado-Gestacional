package com.example.autocuidado.ui.register;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.ui.TelaInicialActivity;
import com.example.autocuidado.ui.register.fragments.AccountFragment;
import com.example.autocuidado.ui.register.fragments.GestationalFragment;
import com.example.autocuidado.ui.register.fragments.WeightFragment;


public class RegisterActivity extends AppCompatActivity {
    private TextView txtTitle, txtStep;
    private RegisterViewModel registerViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        setupButtons();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RegisterViewModel registerViewModel = new ViewModelProvider(this)
                .get(RegisterViewModel.class);

        txtTitle = findViewById(R.id.txtTitle);
        txtStep = findViewById(R.id.txtStep);

        getSupportFragmentManager().addOnBackStackChangedListener(this::updateBackButton);
        updateBackButton();

        getSupportFragmentManager().addOnBackStackChangedListener(this::updateStepUi);
        updateStepUi();
        

        if(savedInstanceState == null){
            openFragment(new AccountFragment(), false);
        }
    }

    private void updateStepUi() {
        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.register_container);

        if (currentFragment instanceof GestationalFragment) {
            txtTitle.setText("Dados gestacionais");
            txtStep.setText("Etapa 3 de 3");
        } else if (currentFragment instanceof WeightFragment) {
            txtTitle.setText("Informações do peso");
            txtStep.setText("Etapa 2 de 3");
        } else {
            txtTitle.setText("Criar sua conta");
            txtStep.setText("Etapa 1 de 3");
        }
    }

    private void updateBackButton() {
        Button btnBack = findViewById(R.id.btnBack);
        boolean hasPreviousStep = getSupportFragmentManager().getBackStackEntryCount() > 0;
        btnBack.setEnabled(hasPreviousStep);
    }

    public void openFragment(Fragment fragment, boolean addToBackStack) {
        var transaction = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.register_container, fragment);

        if(addToBackStack){
            transaction.addToBackStack(null);
        }

        transaction.commit();
    }
    private void setupButtons() {

        Button btnNext = findViewById(R.id.btnNext);
        Button btnBack = findViewById(R.id.btnBack);

        btnNext.setOnClickListener(v -> {

            Fragment fragment = getSupportFragmentManager()
                    .findFragmentById(R.id.register_container);

            if (fragment instanceof RegisterStep) {
                RegisterStep step = (RegisterStep) fragment;

                if (step.onNext()) {
                    nextStep();
                }
            }
        });

        btnBack.setOnClickListener(v -> {

            Fragment fragment = getSupportFragmentManager()
                    .findFragmentById(R.id.register_container);

            if (fragment instanceof RegisterStep) {
                RegisterStep step = (RegisterStep) fragment;

                if (step.onBack()) {
                    previousStep();
                }
            }
        });
    }

    private void nextStep() {


        TextView txtTitle = findViewById(R.id.txtTitle);
        TextView txtStep = findViewById(R.id.txtStep);

        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.register_container);

        if (currentFragment instanceof AccountFragment) {
            openFragment(new WeightFragment(), true);

        } else if (currentFragment instanceof WeightFragment) {
            openFragment(new GestationalFragment(), true);

        } else if (currentFragment instanceof GestationalFragment) {
            finishRegistration();
        }
    }

    private void finishRegistration() {
        Intent telaIncial = new Intent(RegisterActivity.this, TelaInicialActivity.class);
        startActivity(telaIncial);
        finish();
    }

    private void previousStep() {

        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            finish();
        }
    }



}