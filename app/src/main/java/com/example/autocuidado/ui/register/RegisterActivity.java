package com.example.autocuidado.ui.register;

import android.os.Bundle;
import android.widget.Button;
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
import com.example.autocuidado.firebase.FirebaseAuthService;
import com.example.autocuidado.firebase.FirebaseGestanteRepository;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import com.example.autocuidado.sharedpreference.SharedPreferencesPerfilGestante;
import com.example.autocuidado.ui.home.TelaInicialActivity;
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
                        new SharedPreferencesPerfilGestante(getApplicationContext())));
            }
        }).get(RegisterViewModel.class);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        setupButtons();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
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
                startActivity(TelaInicialActivity.criarIntent(
                        this, registerViewModel.getGestanteSalva()));
                finish();
            } else {
                findViewById(R.id.btnNext).setEnabled(result != RegisterViewModel.Result.SAVING);
                updateBackButton();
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

        if (currentFragment instanceof GestationalFragment) {
            txtTitle.setText("Dados gestacionais");
            txtStep.setText("Etapa 4 de 4");
        } else if (currentFragment instanceof WeightFragment) {
            txtTitle.setText("Informações do peso");
            txtStep.setText("Etapa 3 de 4");
        } else if (currentFragment instanceof PersonalFragment) {
            txtTitle.setText("Dados pessoais");
            txtStep.setText("Etapa 2 de 4");
        } else {
            txtTitle.setText("Criar sua conta");
            txtStep.setText("Etapa 1 de 4");
        }
    }

    private void updateBackButton() {
        Button btnBack = findViewById(R.id.btnBack);
        boolean hasPreviousStep = getSupportFragmentManager().getBackStackEntryCount() > 0;
        btnBack.setEnabled(hasPreviousStep && !registerViewModel.isSaving());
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