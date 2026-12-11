package meujogo;

public final class CartaVelocidade extends CartaAbstrata {
    public CartaVelocidade() {
        super("Velocidade", "+10% de velocidade de movimento.", 125);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.aumentarVelocidade(1.10);
    }
}
