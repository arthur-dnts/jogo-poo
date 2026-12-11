package meujogo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Catálogo fixo e ponto único de compra. Sem estado de partida.
public class LojaDeCartas {
    public enum ResultadoCompra { COMPRADA, SEM_MOEDAS, INDISPONIVEL }

    public record Oferta(String id, Carta carta) { }

    private final List<Oferta> ofertas = new ArrayList<>();
    private final Map<String, Oferta> porId = new LinkedHashMap<>();

    public LojaDeCartas() {
        registrar("cura", new CartaCura());
        registrar("velocidade", new CartaVelocidade());
        registrar("escudo", new CartaEscudo());
        registrar("vidaMaxima", new CartaVidaMaxima());
        registrar("segundaChance", new CartaSegundaChance());
        registrar("recargaRapida", new CartaRecargaRapida());
        registrar("dano", new CartaDano());
        registrar("ganancia", new CartaGanancia());
        registrar("lentidao", new CartaLentidao());
        registrar("calmaria", new CartaCalmaria());
        registrar("pacto", new CartaPacto());
    }

    public List<Oferta> getOfertas() { return List.copyOf(ofertas); }

    // Sorteia cartas distintas entre as que ainda podem ser compradas. 
    public List<Oferta> sortear(int quantidade, Jogador jogador, Modificadores modificadores) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser positiva.");
        }
        List<Oferta> elegiveis = new ArrayList<>();
        for (Oferta oferta : ofertas) {
            if (oferta.carta().podeComprar(jogador, modificadores)) {
                elegiveis.add(oferta);
            }
        }
        Collections.shuffle(elegiveis);
        return List.copyOf(elegiveis.subList(0, Math.min(quantidade, elegiveis.size())));
    }

    public ResultadoCompra comprar(String id, Jogador jogador, Modificadores modificadores) {
        Oferta oferta = porId.get(id);
        if (oferta == null) {
            throw new IllegalArgumentException("Carta desconhecida: " + id);
        }
        Carta carta = oferta.carta();
        if (!carta.podeComprar(jogador, modificadores)) {
            return ResultadoCompra.INDISPONIVEL;
        }
        if (!jogador.podePagar(carta.getCusto())) {
            return ResultadoCompra.SEM_MOEDAS;
        }
        jogador.pagar(carta.getCusto());
        carta.aplicar(jogador, modificadores);
        return ResultadoCompra.COMPRADA;
    }

    private void registrar(String id, Carta carta) {
        Oferta oferta = new Oferta(id, carta);
        ofertas.add(oferta);
        porId.put(id, oferta);
    }
}
