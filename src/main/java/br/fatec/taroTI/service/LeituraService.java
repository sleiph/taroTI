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
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

@Service
public class LeituraService {

    private static final int QTD_CARTAS_MENORES = 14;
    private static final int QTD_CARTAS_MAIORES = 22;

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

    public CartaLeituraDTO getLeituraDoDia(HttpServletRequest request) {
        return getCarta(() -> getLeitura(null), request, false);
    }

    public CartaLeituraDTO getLeituraMaiorDoDia(HttpServletRequest request) {
        return getCarta(() -> getLeitura(0), request, true);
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

    private CartaLeituraDTO getCarta(Supplier<Leitura> sortearLeitura, HttpServletRequest request, boolean isMaior) {

        ChaveCacheDTO chaveCache = new ChaveCacheDTO(request.getSession().getId(), getDia(), isMaior);

        CartaLeituraDTO leituraCache = memoizationLeitura.getIfPresent(chaveCache);

        if (leituraCache != null)
            return leituraCache;

        CartaLeituraDTO leitura = getCartaDoBanco(sortearLeitura.get());

        if (leitura != null)
            memoizationLeitura.put(chaveCache, leitura);

        return leitura;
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
