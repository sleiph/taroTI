package br.fatec.taroTI;

import br.fatec.taroTI.dto.CartaLeituraDTO;
import br.fatec.taroTI.modelos.Carta;
import br.fatec.taroTI.service.LeituraService;
import jakarta.servlet.http.HttpServletRequest;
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
    public String home() {
        return "index";
    }

    @GetMapping("/leitura")
    public ModelAndView leitura(HttpServletRequest request) {
        return exibirCarta(leituraService.getLeituraDoDia(request));
    }

    @GetMapping("/maior")
    public ModelAndView maior(
            HttpServletRequest request,
            @RequestParam(
                    name="naipe",
                    required=false
            ) Integer naipe
    ) {
        if (naipe != null && (naipe < 0 || naipe > 4)) {
            return erro(HttpStatus.BAD_REQUEST, "O naipe deve estar entre 0 e 4.");
        }

        return exibirCarta(leituraService.getLeituraMaior(naipe, request));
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
        if (naipe < 0 || naipe > 4) {
            return erro(HttpStatus.BAD_REQUEST, "O naipe deve estar entre 0 e 4.");
        }

        int valorMaximo = naipe == 0 ? 21 : 14;
        int valorMinimo = naipe == 0 ? 0 : 1;
        if (carta < valorMinimo || carta > valorMaximo) {
            return erro(HttpStatus.BAD_REQUEST,
                    "O valor da carta não é válido para o naipe informado.");
        }

        return exibirCarta(leituraService.buscarCarta(naipe, carta, sentido));
    }

    private ModelAndView erro(HttpStatus status, String mensagem) {
        ModelAndView resposta = new ModelAndView("error", status);
        resposta.addObject("status", status.value());
        resposta.addObject("mensagem", mensagem);
        return resposta;
    }

    private ModelAndView exibirCarta(Carta carta) {
        if (carta == null)
            return erro(HttpStatus.NOT_FOUND, "Carta não encontrada.");

        ModelAndView resposta = new ModelAndView("leitura", HttpStatus.OK);
        resposta.addObject("leitura", CartaLeituraDTO.from(carta));
        return resposta;
    }

}
