package br.fatec.taroTI.modelos;

import java.util.HashMap;
import java.util.Map;

public enum NaipeType {

    PAUS(1, "Paus", "paus", "Fogo", "Desenvolvimento"),
    OUROS(2, "Ouros", "ouros", "Terra", "Dados/Infra"),
    ESPADAS(3, "Espadas", "espadas", "Ar", "Análise/Testes"),
    COPAS(4, "Copas", "copos", "Água", "Equipe/CI-CD"),
    MAIOR(0, "Arcana Maior", "maior", null, null);

    private final int valor;
    private final String nome;
    private final String caminho;
    private final String elemento;
    private final String tema;

    private static final Map<Integer, NaipeType> mapaNaipes = new HashMap<>();

    NaipeType(int valor, String nome, String caminho, String elemento, String tema) {
        this.valor = valor;
        this.nome = nome;
        this.caminho = caminho;
        this.elemento = elemento;
        this.tema = tema;
    }

    static{
        for (NaipeType naipe : values()) {
            mapaNaipes.put(naipe.valor, naipe);
        }
    }

    public String getNome() {
        return nome;
    }

    public int getValor() {
        return valor;
    }

    public String getCaminho() {
        return caminho;
    }

    public String getElemento() {
        return elemento;
    }

    public String getTema() {
        return tema;
    }

    public static NaipeType getNaipePorValor(Integer valor) {
        return mapaNaipes.get(valor);
    }

}
