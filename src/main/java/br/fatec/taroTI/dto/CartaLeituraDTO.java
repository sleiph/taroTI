package br.fatec.taroTI.dto;

import br.fatec.taroTI.modelos.Carta;

public record CartaLeituraDTO(String nome, String sentido, String imagem, String rotacao, String descricao,
                             String elemento, String tema) {

    public static CartaLeituraDTO from(Carta carta, String sentido) {
        boolean emPe = "cima".equals(sentido);
        var naipe = carta.getNaipe();
        String imagem = naipe.getCaminho() + "/" + String.format("%02d", carta.getValor());
        String descricao = emPe ? carta.getDescricaoCerta() : carta.getDescricaoTorta();
        return new CartaLeituraDTO(
                carta.toString(), sentido, imagem, emPe ? "0deg" : "180deg", descricao,
                naipe.getElemento(), naipe.getTema()
        );
    }
}
