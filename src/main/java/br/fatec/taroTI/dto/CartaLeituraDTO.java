package br.fatec.taroTI.dto;

import br.fatec.taroTI.modelos.Carta;

public class CartaLeituraDTO {

    private final String nome;
    private final String imagem;
    private final String rotacao;
    private final String descricao;

    public CartaLeituraDTO(String nome, String imagem, String rotacao, String descricao) {
        this.nome = nome;
        this.imagem = imagem;
        this.rotacao = rotacao;
        this.descricao = descricao;
    }

    public static CartaLeituraDTO from(Carta carta) {
        boolean emPe = "cima".equals(carta.getSentido());
        String imagem = carta.getNaipe().getCaminho() + "/" + String.format("%02d", carta.getValor());
        String descricao = emPe ? carta.getDescricaoCerta() : carta.getDescricaoTorta();
        return new CartaLeituraDTO(
                carta.toString(), imagem, emPe ? "0deg" : "180deg", descricao
        );
    }

    public String getNome() {
        return nome;
    }

    public String getImagem() {
        return imagem;
    }

    public String getRotacao() {
        return rotacao;
    }

    public String getDescricao() {
        return descricao;
    }
}
