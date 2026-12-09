package com.example.autocuidado.ui.register;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.view.View;

import com.example.autocuidado.ui.DashboardActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.autocuidado.R;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.remote.firebase.FirebaseGestanteRepository;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import com.example.autocuidado.data.repository.PerfilGestanteRepository;
import com.example.autocuidado.ui.register.fragments.AccountFragment;
import com.example.autocuidado.ui.register.fragments.GestationalFragment;
import com.example.autocuidado.ui.register.fragments.PersonalFragment;
import com.example.autocuidado.ui.register.fragments.WeightFragment;


public class RegisterActivity extends AppCompatActivity {
    private TextView txtTitle, txtStep;
    private RegisterViewModel registerViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerViewModel = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return modelClass.cast(new RegisterViewModel(
                        new FirebaseAuthService(),
                        new FirebaseGestanteRepository(),
                        new PerfilGestanteRepository(getApplicationContext())));
            }
        }).get(RegisterViewModel.class);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        setupButtons();
        View back = findViewById(R.id.btnBack);
        View footer = findViewById(R.id.registerFooter);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            int navigationVisibility = insets.isVisible(WindowInsetsCompat.Type.ime())
                    ? View.GONE : View.VISIBLE;
            back.setVisibility(navigationVisibility);
            footer.setVisibility(navigationVisibility);
            return insets;
        });


        txtTitle = findViewById(R.id.txtTitle);
        txtStep = findViewById(R.id.txtStep);

        getSupportFragmentManager().addOnBackStackChangedListener(this::updateBackButton);
        updateBackButton();

        getSupportFragmentManager().addOnBackStackChangedListener(this::updateStepUi);
        updateStepUi();

        OnBackPressedCallback savingBackCallback = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                // Aguarda o resultado do cadastro.
            }
        };
        getOnBackPressedDispatcher().addCallback(this, savingBackCallback);
        registerViewModel.getRegistrationResult().observe(this, result -> {
            savingBackCallback.setEnabled(result == RegisterViewModel.Result.SAVING);
            if (result == RegisterViewModel.Result.SAVED) {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                findViewById(R.id.btnNext).setEnabled(result != RegisterViewModel.Result.SAVING);
                updateBackButton();
                updateStepUi();
                if (result == RegisterViewModel.Result.FAILED
                        || result == RegisterViewModel.Result.INCOMPLETE) {
                    String message = result == RegisterViewModel.Result.INCOMPLETE
                            ? "Volte e preencha todas as etapas do cadastro."
                            : "Não foi possível concluir o cadastro. Verifique os dados e tente novamente.";
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                }
            }
        });
        

        if(savedInstanceState == null){
            openFragment(new AccountFragment(), false);
        }
    }

    private void updateStepUi() {
        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.register_container);
        int step = 1;
        int title = R.string.register_ihc_account_title;
        if (currentFragment instanceof PersonalFragment) {
            step = 2;
            title = R.string.register_ihc_personal_title;
        } else if (currentFragment instanceof WeightFragment) {
            step = 3;
            title = R.string.register_ihc_weight_title;
        } else if (currentFragment instanceof GestationalFragment) {
            step = 4;
            title = R.string.register_ihc_gestation_title;
        }
        txtTitle.setText(title);
        txtStep.setText(getString(R.string.register_ihc_step, step));
        LinearProgressIndicator progress = findViewById(R.id.registerProgress);
        progress.setProgressCompat(step, true);
        findViewById(R.id.imgPregnant).setVisibility(step == 4 ? View.VISIBLE : View.GONE);
        MaterialButton next = findViewById(R.id.btnNext);
        next.setText(registerViewModel.isSaving() ? R.string.register_ihc_saving
                : step == 4 ? R.string.register_ihc_finish : R.string.register_ihc_continue);
        if (step == 4) next.setIcon(null);
        else next.setIconResource(R.drawable.ic_register_forward);
    }

    private void updateBackButton() {
        findViewById(R.id.btnBack).setEnabled(!registerViewModel.isSaving());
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

            if (registerViewModel.isSaving()) return;
            if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
                finish();
            } else if (fragment instanceof RegisterStep && ((RegisterStep) fragment).onBack()) {
                previousStep();
            }
        });
    }

    private void nextStep() {


        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.register_container);

        if (currentFragment instanceof AccountFragment) {
            openFragment(new PersonalFragment(), true);

        } else if (currentFragment instanceof PersonalFragment) {
            openFragment(new WeightFragment(), true);

        } else if (currentFragment instanceof WeightFragment) {
            openFragment(new GestationalFragment(), true);

        } else if (currentFragment instanceof GestationalFragment) {
            finishRegistration();
        }
    }

    private void finishRegistration() {
        registerViewModel.salvarCadastro();
    }

    private void previousStep() {

        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            finish();
        }
    }



}
