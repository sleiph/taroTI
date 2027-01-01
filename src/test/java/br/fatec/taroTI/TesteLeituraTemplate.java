package br.fatec.taroTI;

import br.fatec.taroTI.dto.CartaLeituraDTO;
import br.fatec.taroTI.modelos.Carta;
import br.fatec.taroTI.modelos.NaipeType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TesteLeituraTemplate {

    @ParameterizedTest
    @CsvSource({
            "cima, 0deg, O Mago",
            "baixo, 180deg, O Mago (Invertida)",
            "outro, 180deg, O Mago (Invertida)"
    })
    void tituloIndicaSeACartaEstaInvertida(String sentido, String rotacao, String titulo) {
        String pagina = renderizar(new CartaLeituraDTO("O Mago", sentido, "maior/01", rotacao, "", null, null));

        assertTrue(pagina.contains("<h2>" + titulo + "</h2>"), "Título visível da carta");
        assertTrue(pagina.contains("<title>TaroTI - " + titulo + "</title>"), "Título da aba");
    }

    @ParameterizedTest
    @CsvSource({
            "PAUS, Fogo, Desenvolvimento",
            "OUROS, Terra, Dados",
            "ESPADAS, Ar, Análise",
            "COPAS, Água, Equipe"
    })
    void exibeElementoETemaDosNaipesMenores(NaipeType naipe, String elemento, String tema) {
        String pagina = renderizar(leituraDoNaipe(naipe));
        assertTrue(pagina.contains("Elemento: " + elemento));
        assertTrue(pagina.contains("Tema: " + tema));
    }

    @Test
    void arcanaMaiorNaoExibeElementoOuTema() {
        String pagina = renderizar(leituraDoNaipe(NaipeType.MAIOR));
        assertFalse(pagina.contains("Elemento:"));
        assertFalse(pagina.contains("Tema:"));
    }

    private CartaLeituraDTO leituraDoNaipe(NaipeType naipe) {
        Carta carta = mock(Carta.class);
        when(carta.getNaipe()).thenReturn(naipe);
        when(carta.getValor()).thenReturn(1);
        return CartaLeituraDTO.from(carta, "baixo");
    }

    private String renderizar(CartaLeituraDTO leitura) {
        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        var context = new Context();
        context.setVariable("leitura", leitura);
        return engine.process("leitura", context);
    }
}
