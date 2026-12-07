package com.example.autocuidado.ui.register;

import com.example.autocuidado.helpers.ValidadorCadastro;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.autocuidado.model.Gestante;
import com.example.autocuidado.model.PerfilGestante;
import com.example.autocuidado.model.RegistroPeso;

import java.time.LocalDate;
import java.util.Collections;

public class RegisterViewModel extends ViewModel {

    enum Result { SAVING, SAVED, FAILED, INCOMPLETE }

    private final MutableLiveData<Result> registrationResult = new MutableLiveData<>();
    private PerfilGestante perfilSalvo;
    private double prePregnancyWeightKg;
    private double currentWeightKg;
    private int heightCm;
    private String lastMenstrualPeriod;
    private String email;
    private String password;
    private String fullName;
    private String birthDate;

    LiveData<Result> getRegistrationResult() {
        return registrationResult;
    }

    boolean isSaving() {
        return registrationResult.getValue() == Result.SAVING;
    }

    public PerfilGestante criarPerfilGestante() {
        if (!ValidadorCadastro.dadosGestanteValidos(fullName, birthDate, lastMenstrualPeriod,
                prePregnancyWeightKg, currentWeightKg, heightCm)) {
            return null;
        }

        Gestante gestante = new Gestante(LocalDate.parse(lastMenstrualPeriod),
                prePregnancyWeightKg, heightCm / 100.0, LocalDate.parse(birthDate), fullName);
        RegistroPeso pesoInicial = new RegistroPeso(LocalDate.now(), currentWeightKg);
        return new PerfilGestante(gestante, Collections.singletonList(pesoInicial));
    }

    void informarResultado(Result resultado) {
        registrationResult.setValue(resultado);
    }

    void confirmarCadastro(PerfilGestante perfil) {
        perfilSalvo = perfil;
        password = null;
        informarResultado(Result.SAVED);
    }

    PerfilGestante getPerfilSalvo() {
        return perfilSalvo;
    }

    public void setPersonalData(String fullName, String birthDate) {
        this.fullName = fullName;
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
