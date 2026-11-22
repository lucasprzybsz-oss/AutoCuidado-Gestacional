package com.example.autocuidado.model;
public class Gestante {
    private String id, dataUltimaMenstruacao, dataUltrassom, fonteDatacao;
    private Integer idadeGestacionalUltrassomDias;
    private double pesoPreGestacional, altura;
    public Gestante() {}
    public Gestante(String id, String dum, String ultrassom, Integer idadeUS, String fonte, double peso, double altura) {
        this.id=id; this.dataUltimaMenstruacao=dum; this.dataUltrassom=ultrassom;
        this.idadeGestacionalUltrassomDias=idadeUS; this.fonteDatacao=fonte;
        this.pesoPreGestacional=peso; this.altura=altura;
    }
    public String getId(){return id;}
    public String getDataUltimaMenstruacao(){return dataUltimaMenstruacao;}
    public String getDataUltrassom(){return dataUltrassom;}
    public Integer getIdadeGestacionalUltrassomDias(){return idadeGestacionalUltrassomDias;}
    public String getFonteDatacao(){return fonteDatacao;}
    public double getPesoPreGestacional(){return pesoPreGestacional;}
    public double getAltura(){return altura;}
}
