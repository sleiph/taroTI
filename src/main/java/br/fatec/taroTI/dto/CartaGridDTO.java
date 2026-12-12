package br.fatec.taroTI.dto;

public class CartaGridDTO {

    private final String nome;
    private final String imagem;
    private final int naipe;
    private final int valor;

    public CartaGridDTO(String nome, String imagem, int naipe, int valor) {
        this.nome = nome;
        this.imagem = imagem;
        this.naipe = naipe;
        this.valor = valor;
    }

    public String getNome() {
        return nome;
    }

    public String getImagem() {
        return imagem;
    }

    public int getNaipe() {
        return naipe;
    }

    public int getValor() {
        return valor;
    }
}
