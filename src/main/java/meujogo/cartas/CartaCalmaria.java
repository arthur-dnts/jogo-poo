package meujogo;

public final class CartaCalmaria extends CartaAbstrata {
    public CartaCalmaria() {
        super("Calmaria", "−10 inimigos na próxima onda.", 300);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.reduzirQuantidadeInimigosProximaOnda(10);
    }
}
