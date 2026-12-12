package br.fatec.taroTI.service;

import br.fatec.taroTI.dto.ChaveCacheDTO;
import br.fatec.taroTI.dto.CartaGridDTO;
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

@Service
public class LeituraService {

    @Autowired
    CartaRepo cartaRepositorio;

    private final Cache<ChaveCacheDTO, Carta> memoizationLeitura;

    public LeituraService() {
        this.memoizationLeitura = CacheBuilder.newBuilder()
                .expireAfterAccess(Duration.ofHours(24))
                .build();
    }

    public Carta getCartaByValor(Integer valor, NaipeType naipe) {
        return cartaRepositorio.findByValorAndNaipe(valor, naipe);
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

    public Leitura getLeitura(Integer naipe) {
        Random random = new Random();

        if (naipe == null)
            naipe = random.nextInt(4) + 1;

        int valor = getValor(random, naipe);
        String sentido = (random.nextBoolean()) ? "cima" : "baixo";

        return new Leitura(naipe, valor, sentido);
    }

    public Leitura getLeituraDireta(Integer naipe, Integer valor, String sentido) {
        return new Leitura(naipe, valor, sentido);
    }

    public Carta getLeituraDoDia(HttpServletRequest request) {
        return getCarta(getLeitura(null), request, false);
    }

    public Carta getLeituraMaior(HttpServletRequest request) {
        return getCarta(getLeitura(0), request, true);
    }

    public Carta buscarCarta(Integer naipe, Integer valor, String sentido) {
        return getCartaDoBanco(getLeituraDireta(naipe, valor, sentido));
    }

    protected int getValor(Random random, int naipe) {
        return (naipe > 0) ?
                (random.nextInt(14) + 1) :
                (random.nextInt(22));
    }

    public Carta getCarta(Leitura leitura, HttpServletRequest request, boolean isMaior) {

        ChaveCacheDTO chaveCache = new ChaveCacheDTO(request.getSession().getId(), getDia(), isMaior);

        Carta cartaCache = memoizationLeitura.getIfPresent(chaveCache);

        if (cartaCache != null)
            return cartaCache;

        Carta carta = getCartaDoBanco(leitura);

        if (carta != null)
            memoizationLeitura.put(chaveCache, carta);

        return carta;
    }

    public Carta getCartaDoBanco(Leitura leitura) {
        NaipeType naipeType = NaipeType.getNaipePorValor(leitura.getNaipe());
        Carta carta = getCartaByValor(leitura.getValor(), naipeType);
        if (carta != null)
            carta.setSentido(leitura.getSentido());
        return carta;
    }

    protected LocalDateTime getDia() {
        return LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
    }

}
