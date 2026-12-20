package br.fatec.taroTI;

import br.fatec.taroTI.dto.CartaLeituraDTO;
import br.fatec.taroTI.service.LeituraService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class TaroTiController {

    private final LeituraService leituraService;

    public TaroTiController(LeituraService leituraService) {
        this.leituraService = leituraService;
    }

    @GetMapping("/")
    public ModelAndView home() {
        ModelAndView resposta = new ModelAndView("index", HttpStatus.OK);
        resposta.addObject("cartas", leituraService.listarCartas());
        return resposta;
    }

    @GetMapping("/leitura")
    public ModelAndView leitura(HttpServletRequest request, HttpServletResponse response) {
        return exibirCarta(leituraService.getLeituraDoDia(request, response));
    }

    @GetMapping("/maior")
    public ModelAndView maior(HttpServletRequest request, HttpServletResponse response) {
        return exibirCarta(leituraService.getLeituraMaiorDoDia(request, response));
    }

    @GetMapping("/carta")
    public ModelAndView carta(
            @RequestParam(
                    name="naipe",
                    required=false,
                    defaultValue="00"
            ) Integer naipe,
            @RequestParam(
                    name="carta",
                    required=false,
                    defaultValue="00"
            ) Integer carta,
            @RequestParam(
                    name="sentido",
                    required=false,
                    defaultValue="cima"
            ) String sentido
    ) {
        if (!leituraService.isNaipeValido(naipe))
            return erro(HttpStatus.BAD_REQUEST, "O naipe deve estar entre 0 e 4.");

        if (!leituraService.isCartaValida(naipe, carta))
            return erro(HttpStatus.BAD_REQUEST,
                    "O valor da carta não é válido para o naipe informado.");

        return exibirCarta(leituraService.buscarCarta(naipe, carta, sentido));
    }

    private ModelAndView erro(HttpStatus status, String mensagem) {
        ModelAndView resposta = new ModelAndView("error", status);
        resposta.addObject("status", status.value());
        resposta.addObject("mensagem", mensagem);
        return resposta;
    }

    private ModelAndView exibirCarta(CartaLeituraDTO leitura) {
        if (leitura == null)
            return erro(HttpStatus.NOT_FOUND, "Carta não encontrada.");

        ModelAndView resposta = new ModelAndView("leitura", HttpStatus.OK);
        resposta.addObject("leitura", leitura);
        return resposta;
    }

}
