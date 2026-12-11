package meujogo;

public final class CartaLentidao extends CartaAbstrata {
    public CartaLentidao() {
        super("Lentidão", "Inimigos 10% mais lentos na próxima onda.", 125);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.reduzirVelocidadeInimigosProximaOnda(0.90);
    }
}
