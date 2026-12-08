package com.example.autocuidado.ui.register;

import com.example.autocuidado.validation.ValidadorCadastro;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.autocuidado.callback.Callback;
import com.example.autocuidado.data.remote.firebase.FirebaseAuthService;
import com.example.autocuidado.data.repository.GestanteRepository;
import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.data.repository.PerfilGestanteRepository;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.model.RegistroPeso;

import java.time.LocalDate;
import java.util.Collections;

public class RegisterViewModel extends ViewModel {

    enum Result { SAVING, SAVED, FAILED, INCOMPLETE }

    private final MutableLiveData<Result> registrationResult = new MutableLiveData<>();
    private final FirebaseAuthService auth;
    private final GestanteRepository repositorio;
    private final PerfilGestanteRepository cache;
    private double prePregnancyWeightKg;
    private double currentWeightKg;
    private int heightCm;
    private String lastMenstrualPeriod;
    private String email;
    private String password;
    private String fullName;
    private String birthDate;

    RegisterViewModel(FirebaseAuthService auth, GestanteRepository repositorio,
                      PerfilGestanteRepository cache) {
        this.auth = auth;
        this.repositorio = repositorio;
        this.cache = cache;
    }

    LiveData<Result> getRegistrationResult() {
        return registrationResult;
    }

    boolean isSaving() {
        return registrationResult.getValue() == Result.SAVING;
    }

    public PerfilGestante criarPerfilGestante() {
        if (!ValidadorCadastro.dadosGestanteValidos(birthDate, lastMenstrualPeriod,
                prePregnancyWeightKg, currentWeightKg, heightCm)) {
            return null;
        }

        LocalDate nascimento = birthDate == null ? null : LocalDate.parse(birthDate);
        Gestante gestante = new Gestante(LocalDate.parse(lastMenstrualPeriod),
                prePregnancyWeightKg, heightCm / 100.0, nascimento, fullName,
                email == null ? null : email.trim());
        RegistroPeso pesoInicial = new RegistroPeso(LocalDate.now(), currentWeightKg);
        return new PerfilGestante(gestante, Collections.singletonList(pesoInicial));
    }

    void salvarCadastro() {
        if (isSaving()) {
            return;
        }
        PerfilGestante perfil = criarPerfilGestante();
        if (perfil == null || !ValidadorCadastro.emailValido(email)
                || !ValidadorCadastro.senhaValida(password)) {
            registrationResult.setValue(Result.INCOMPLETE);
            return;
        }

        registrationResult.setValue(Result.SAVING);
        String uid = auth.obterUidAtual();
        if (uid != null && email.trim().equalsIgnoreCase(auth.obterEmailAtual())) {
            repositorio.buscarPorId(uid, new Callback<Gestante>() {
                @Override
                public void onSuccess(Gestante existente) {
                    if (existente == null) {
                        persistirCadastro(perfil, uid);
                    } else {
                        cache.atualizarCadastro(uid, existente);
                        confirmarCadastro();
                    }
                }

                @Override
                public void onError(Exception erro) {
                    registrationResult.setValue(Result.FAILED);
                }
            });
            return;
        }

        auth.cadastrar(email, password, new Callback<String>() {
            @Override
            public void onSuccess(String uidCriado) {
                persistirCadastro(perfil, uidCriado);
            }

            @Override
            public void onError(Exception erro) {
                registrationResult.setValue(Result.FAILED);
            }
        });
    }

    private void persistirCadastro(PerfilGestante perfil, String uid) {
        repositorio.salvarCadastro(perfil, uid, new Callback<Void>() {
            @Override
            public void onSuccess(Void ignorado) {
                cache.salvarNovoCadastro(uid, perfil);
                confirmarCadastro();
            }

            @Override
            public void onError(Exception erro) {
                registrationResult.setValue(Result.FAILED);
            }
        });
    }

    private void confirmarCadastro() {
        password = null;
        registrationResult.setValue(Result.SAVED);
    }

    public void setPersonalData(String fullName, String birthDate) {
        this.fullName = ValidadorCadastro.preenchido(fullName) ? fullName.trim() : null;
        this.birthDate = birthDate;
    }
    public void setAccount(String email, String password) {
        this.email = email;
        this.password = password;
    }
    public void setWeights(double prePregnancyWeightKg, double currentWeightKg) {
        this.prePregnancyWeightKg = prePregnancyWeightKg;
        this.currentWeightKg = currentWeightKg;
    }
    public void setGestationalData(int heightCm, String lastMenstrualPeriod) {
        this.heightCm = heightCm;
        this.lastMenstrualPeriod = lastMenstrualPeriod;
    }

    public double getPrePregnancyWeightKg() {return prePregnancyWeightKg;}

    public double getCurrentWeightKg() {return currentWeightKg;}

    public int getHeightCm() {return heightCm;}

    public String getLastMenstrualPeriod() {return lastMenstrualPeriod;}

    public String getEmail() {return email;}

    public String getPassword() {return password;}

    public String getFullName() {return fullName;}

    public String getBirthDate() {return birthDate;}
}
