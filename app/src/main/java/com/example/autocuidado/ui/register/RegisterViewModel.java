package com.example.autocuidado.ui.register;

import androidx.lifecycle.ViewModel;

public class RegisterViewModel extends ViewModel {

    private double prePregnancyWeightKg;
    private double currentWeightKg;
    private int heightCm;
    private String lastMenstrualPeriod;
    private String email;
    private String password;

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




}
