package meujogo;

public final class CartaGanancia extends CartaAbstrata {
    public CartaGanancia() {
        super("Ganância", "+25% de moedas na próxima onda.", 150);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.aumentarMoedasProximaOnda(1.25);
    }
}
