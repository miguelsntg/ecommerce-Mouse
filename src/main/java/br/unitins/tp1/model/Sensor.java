package br.unitins.tp1.model;

import jakarta.persistence.Entity;

@Entity
public class Sensor extends DefaultEntity {

    private String nome;
    private String fabricante;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getFabricante() {
        return fabricante;
    }

    public void setFabricante(String fabricante) {
        this.fabricante = fabricante;
    }
}
