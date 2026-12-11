package meujogo;

public final class CartaRecargaRapida extends CartaAbstrata {
    public CartaRecargaRapida() {
        super("Recarga rápida", "-10% no intervalo entre golpes.", 125);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.reduzirRecarga(0.90);
    }
}
