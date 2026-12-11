package meujogo;

public final class CartaCura extends CartaAbstrata {
    private static final int CURA = 50;

    public CartaCura() {
        super("Cura", "Recupera 50 pontos de vida", 250);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        jogador.curar(CURA);
    }
}
