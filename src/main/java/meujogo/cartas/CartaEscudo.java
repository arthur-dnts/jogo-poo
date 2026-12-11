package meujogo;

public final class CartaEscudo extends CartaAbstrata {
    private static final double AUMENTO = 1.0;

    public CartaEscudo() {
        super("Escudo", "+1.0 s na proteção após levar dano.", 150);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.aumentarProtecao(AUMENTO);
    }
}
