package com.example.autocuidado.model;
public class RegistroPeso {
    private String id, data;
    private double pesoKg;
    public RegistroPeso(){}
    public RegistroPeso(String id,String data,double pesoKg){this.id=id;this.data=data;this.pesoKg=pesoKg;}
    public String getId(){return id;}
    public String getData(){return data;}
    public double getPesoKg(){return pesoKg;}
}
