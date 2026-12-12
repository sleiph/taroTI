package br.fatec.taroTI;

import br.fatec.taroTI.modelos.Carta;
import br.fatec.taroTI.service.LeituraService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TaroTiController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaroTiController.class);

    private final LeituraService leituraService;

    public TaroTiController(LeituraService leituraService) {
        this.leituraService = leituraService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/leitura")
    public String leitura(HttpServletRequest request, Model model) {
        return exibirCarta(leituraService.getLeituraDoDia(request), model, "Carta não encontrada.");
    }

    @GetMapping("/maior")
    public String maior(
            HttpServletRequest request,
            @RequestParam(
                    name="naipe",
                    required=false
            ) Integer naipe,
            Model model
    ) {

        return exibirCarta(leituraService.getLeituraMaior(naipe, request), model,
                "Carta não encontrada: naipe=" + naipe);
    }

    @GetMapping("/carta")
    public String carta(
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
            ) String sentido,
            Model model
    ) {

        return exibirCarta(leituraService.buscarCarta(naipe, carta, sentido), model,
                "Carta não encontrada: naipe=" + naipe + ", carta=" + carta + ", sentido=" + sentido);
    }

    private String exibirCarta(Carta carta, Model model, String mensagemErro) {
        if (carta == null) {
            LOGGER.error(mensagemErro);
            return "leitura";
        }

        String caminho = carta.getNaipe().getCaminho() + "/" + String.format("%02d", carta.getValor());
        model.addAttribute("carta", carta);
        model.addAttribute("caminho", caminho);
        return "leitura";
    }

}
