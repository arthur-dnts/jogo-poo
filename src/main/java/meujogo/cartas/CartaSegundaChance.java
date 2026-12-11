package meujogo;

public final class CartaSegundaChance extends CartaAbstrata {
    public CartaSegundaChance() {
        super("Segunda chance", "Revive uma vez com metade da vida.", 500);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.ativarSegundaChance();
    }

    @Override
    public boolean podeComprar(Jogador jogador, Modificadores modificadores) {
        return !modificadores.temSegundaChance();
    }
}
