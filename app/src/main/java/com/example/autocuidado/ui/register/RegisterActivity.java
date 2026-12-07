package com.example.autocuidado.ui.register;

import com.example.autocuidado.helpers.ValidadorCadastro;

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
import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.firebase.FirebaseAuthService;
import com.example.autocuidado.firebase.FirebaseGestanteRepository;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.sharedpreference.SharedPreferencesPerfilGestante;
import com.example.autocuidado.ui.TelaInicialActivity;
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
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        setupButtons();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        registerViewModel = new ViewModelProvider(this)
                .get(RegisterViewModel.class);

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
                PerfilGestante perfil = registerViewModel.getPerfilSalvo();
                String uid = new FirebaseAuthService().obterUidAtual();
                if (uid != null) {
                    new SharedPreferencesPerfilGestante(this).salvar(uid, perfil);
                }
                startActivity(TelaInicialActivity.criarIntent(this, perfil));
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
        if (registerViewModel.isSaving()) {
            return;
        }
        PerfilGestante perfil = registerViewModel.criarPerfilGestante();
        String email = registerViewModel.getEmail();
        String senha = registerViewModel.getPassword();
        if (perfil == null || !ValidadorCadastro.emailValido(email)
                || !ValidadorCadastro.senhaValida(senha)) {
            registerViewModel.informarResultado(RegisterViewModel.Result.INCOMPLETE);
            return;
        }

        registerViewModel.informarResultado(RegisterViewModel.Result.SAVING);
        FirebaseAuthService auth = new FirebaseAuthService();
        String uid = auth.obterUidAtual();
        if (uid != null && email.equalsIgnoreCase(auth.obterEmailAtual())) {
            FirebaseGestanteRepository repositorio = new FirebaseGestanteRepository();
            repositorio.buscarPorId(uid, new Callback<PerfilGestante>() {
                @Override
                public void onSuccess(PerfilGestante perfilExistente) {
                    if (perfilExistente == null) {
                        salvarGestante(perfil, uid);
                    } else {
                        registerViewModel.confirmarCadastro(perfilExistente);
                    }
                }

                @Override
                public void onError(Exception erro) {
                    registerViewModel.informarResultado(RegisterViewModel.Result.FAILED);
                }
            });
            return;
        }

        auth.cadastrar(email, senha, new Callback<String>() {
            @Override
            public void onSuccess(String uidCriado) {
                salvarGestante(perfil, uidCriado);
            }

            @Override
            public void onError(Exception erro) {
                registerViewModel.informarResultado(RegisterViewModel.Result.FAILED);
            }
        });
    }

    private void salvarGestante(PerfilGestante perfil, String uid) {
        new FirebaseGestanteRepository().salvarCadastro(perfil, uid, new Callback<Void>() {
            @Override
            public void onSuccess(Void ignorado) {
                registerViewModel.confirmarCadastro(perfil);
            }

            @Override
            public void onError(Exception erro) {
                registerViewModel.informarResultado(RegisterViewModel.Result.FAILED);
            }
        });
    }

    private void previousStep() {

        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            finish();
        }
    }



}