package io.github.dleoni04;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;

public class Deposito {
    @JsonProperty("nome_deposito")
    private String nome;
    @JsonProperty("indirizzo_deposito")
    private String indirizzo;
    @JsonProperty("treni_in_deposito")
    private Map<String, Treno> treni;


    public Deposito(){}

    public Deposito(String nome, String indirizzo) { // non passo la lista nei parametri così viene inizializzata vuota
        this.nome = nome;
        this.indirizzo = indirizzo;
        this.treni = new HashMap<>();
    }

    // Metodi GET/SET   
    // Nome

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    // Indirizzo

    public String getIndirizzo() {
        return indirizzo;
    }

    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    // Treno

    public Map<String, Treno> getTreni() {
        return treni;
    }

    public void setTreni(Map<String, Treno> treni) {
        this.treni = treni;
    }

    @Override
    public String toString() {
        return "\n=== INFO DEPOSITO ===" + "\nNome: " + nome + "\nIndirizzo=" + indirizzo + "\nTreni=" + treni;
    }
}

