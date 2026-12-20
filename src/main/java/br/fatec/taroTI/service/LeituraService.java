package br.fatec.taroTI.service;

import br.fatec.taroTI.dto.ChaveCacheDTO;
import br.fatec.taroTI.dto.CartaGridDTO;
import br.fatec.taroTI.dto.CartaLeituraDTO;
import br.fatec.taroTI.dto.Leitura;
import br.fatec.taroTI.modelos.Carta;
import br.fatec.taroTI.modelos.NaipeType;
import br.fatec.taroTI.repositorios.CartaRepo;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class LeituraService {

    private static final int QTD_CARTAS_MENORES = 14;
    private static final int QTD_CARTAS_MAIORES = 22;
    private static final String COOKIE_LEITOR = "taroti_leitor";
    private static final Duration DURACAO_COOKIE_LEITOR = Duration.ofDays(30);

    @Autowired
    CartaRepo cartaRepositorio;

    private final Cache<ChaveCacheDTO, CartaLeituraDTO> memoizationLeitura;

    public LeituraService() {
        this.memoizationLeitura = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofHours(24))
                .build();
    }

    public List<CartaGridDTO> listarCartas() {
        return cartaRepositorio.findAll().stream()
                .sorted(Comparator
                        .comparingInt((Carta carta) -> carta.getNaipe().getValor())
                        .thenComparingInt(Carta::getValor))
                .map(carta -> new CartaGridDTO(
                        carta.toString(),
                        carta.getNaipe().getCaminho() + "/" + String.format("%02d", carta.getValor()),
                        carta.getNaipe().getValor(),
                        carta.getValor()
                ))
                .toList();
    }

    public CartaLeituraDTO getLeituraDoDia(HttpServletRequest request, HttpServletResponse response) {
        return getCarta(() -> getLeitura(null), request, response, false);
    }

    public CartaLeituraDTO getLeituraMaiorDoDia(HttpServletRequest request, HttpServletResponse response) {
        return getCarta(() -> getLeitura(0), request, response, true);
    }

    public CartaLeituraDTO buscarCarta(Integer naipe, Integer valor, String sentido) {
        return getCartaDoBanco(getLeituraDireta(naipe, valor, sentido));
    }

    public boolean isNaipeValido(Integer naipe) {
        return naipe >= 0 && naipe <= 4;
    }

    public boolean isCartaValida(Integer naipe, Integer carta) {
        int valorMaximo = naipe == 0 ? QTD_CARTAS_MAIORES : QTD_CARTAS_MENORES;
        int valorMinimo = naipe == 0 ? 0 : 1;

        return carta >= valorMinimo && carta <= valorMaximo;
    }

    protected int getValorAleatorio(Random random, int naipe) {
        return (naipe > 0) ?
                (random.nextInt(QTD_CARTAS_MENORES) + 1) :
                (random.nextInt(QTD_CARTAS_MAIORES));
    }

    private Leitura getLeitura(Integer naipe) {
        Random random = new Random();

        if (naipe == null)
            naipe = random.nextInt(4) + 1;

        int valor = getValorAleatorio(random, naipe);
        String sentido = (random.nextBoolean()) ? "cima" : "baixo";

        return new Leitura(naipe, valor, sentido);
    }

    private Carta getCartaByValor(Integer valor, NaipeType naipe) {
        return cartaRepositorio.findByValorAndNaipe(valor, naipe);
    }

    private Leitura getLeituraDireta(Integer naipe, Integer valor, String sentido) {
        return new Leitura(naipe, valor, sentido);
    }

    private CartaLeituraDTO getCarta(Supplier<Leitura> sortearLeitura, HttpServletRequest request, HttpServletResponse response, boolean isMaior) {

        ChaveCacheDTO chaveCache = new ChaveCacheDTO(getIdLeitor(request, response), getDia(), isMaior);

        CartaLeituraDTO leituraCache = memoizationLeitura.getIfPresent(chaveCache);

        if (leituraCache != null)
            return leituraCache;

        CartaLeituraDTO leitura = getCartaDoBanco(sortearLeitura.get());

        if (leitura != null)
            memoizationLeitura.put(chaveCache, leitura);

        return leitura;
    }

    private String getIdLeitor(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_LEITOR.equals(cookie.getName()) && isUuidValido(cookie.getValue()))
                    return cookie.getValue();
            }
        }

        String novoId = UUID.randomUUID().toString();

        ResponseCookie cookie = ResponseCookie.from(COOKIE_LEITOR, novoId)
                .path("/")
                .maxAge(DURACAO_COOKIE_LEITOR)
                .httpOnly(true)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return novoId;
    }

    private boolean isUuidValido(String valor) {
        try {
            UUID.fromString(valor);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private CartaLeituraDTO getCartaDoBanco(Leitura leitura) {
        NaipeType naipeType = NaipeType.getNaipePorValor(leitura.naipe());
        Carta carta = getCartaByValor(leitura.valor(), naipeType);
        return carta == null ? null : CartaLeituraDTO.from(carta, leitura.sentido());
    }

    protected LocalDateTime getDia() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
    }

}
