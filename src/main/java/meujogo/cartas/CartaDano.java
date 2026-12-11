package meujogo;

public final class CartaDano extends CartaAbstrata {
    public CartaDano() {
        super("Dano", "+10 de dano no golpe.", 125);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.aumentarDanoFixo(10);
    }
}
