package meujogo;

public final class CartaVidaMaxima extends CartaAbstrata {
    private static final int BONUS = 20;
    private static final int CURA_PARCIAL = 10;

    public CartaVidaMaxima() {
        super("Vida máxima", "+20 de vida máxima e +10 de cura.", 300);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.aumentarVidaMaxima(BONUS);
        jogador.curar(CURA_PARCIAL);
    }
}
