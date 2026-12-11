package meujogo;

// Efeitos que valem somente para a onda em curso. Objeto imutável.
public final class BonificacaoOnda {
    private final double multiplicadorMoedas;
    private final double multiplicadorVelocidadeInimigos;
    private final int reducaoQuantidade;

    public BonificacaoOnda(double multiplicadorMoedas,
                           double multiplicadorVelocidadeInimigos,
                           int reducaoQuantidade) {
        if (!Double.isFinite(multiplicadorMoedas) || multiplicadorMoedas <= 0
            || !Double.isFinite(multiplicadorVelocidadeInimigos)
            || multiplicadorVelocidadeInimigos <= 0
            || reducaoQuantidade < 0) {
            throw new IllegalArgumentException("Bonificações de onda inválidas.");
        }
        this.multiplicadorMoedas = multiplicadorMoedas;
        this.multiplicadorVelocidadeInimigos = multiplicadorVelocidadeInimigos;
        this.reducaoQuantidade = reducaoQuantidade;
    }

    public static BonificacaoOnda neutra() {
        return new BonificacaoOnda(1.0, 1.0, 0);
    }

    public double getMultiplicadorMoedas() { return multiplicadorMoedas; }

    public double getMultiplicadorVelocidadeInimigos() { return multiplicadorVelocidadeInimigos; }

    public int getReducaoQuantidade() { return reducaoQuantidade; }
}
