package br.fatec.taroTI.dto;

import br.fatec.taroTI.modelos.Carta;

public record CartaLeituraDTO(String nome, String sentido, String imagem, String rotacao, String descricao) {

    public static CartaLeituraDTO from(Carta carta, String sentido) {
        boolean emPe = "cima".equals(sentido);
        String imagem = carta.getNaipe().getCaminho() + "/" + String.format("%02d", carta.getValor());
        String descricao = emPe ? carta.getDescricaoCerta() : carta.getDescricaoTorta();
        return new CartaLeituraDTO(
                carta.toString(), sentido, imagem, emPe ? "0deg" : "180deg", descricao
        );
    }
}
