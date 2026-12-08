package com.example.autocuidado.model;
public class Duvida implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private String id, categoria, descricao, dataCriacao;
    private boolean conversada;
    public Duvida(){}
    public Duvida(String id,String categoria,String descricao,String dataCriacao,boolean conversada){
        this.id=id;this.categoria=categoria;this.descricao=descricao;this.dataCriacao=dataCriacao;this.conversada=conversada;
    }
    public String getId(){return id;}
    public String getCategoria(){return categoria;}
    public String getDescricao(){return descricao;}
    public String getDataCriacao(){return dataCriacao;}
    public boolean isConversada(){return conversada;}
    public void setDescricao(String descricao){this.descricao=descricao;}
    public void setConversada(boolean conversada){this.conversada=conversada;}
}
