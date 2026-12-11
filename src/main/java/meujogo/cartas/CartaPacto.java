package meujogo;

// Risco e recompensa: dois efeitos aplicados em conjunto.
public final class CartaPacto extends CartaAbstrata {
    public CartaPacto() {
        super("Pacto", "+50% de dano, −50% de vida máxima.", 250);
    }

    @Override
    public void aplicar(Jogador jogador, Modificadores modificadores) {
        modificadores.aumentarDanoPercentual(1.50);
        modificadores.reduzirVidaMaximaPercentual(0.50);
        modificadores.registrarPacto();
        jogador.limitarVidaAoMaximo();
    }

    @Override
    public boolean podeComprar(Jogador jogador, Modificadores modificadores) {
        return !modificadores.temPacto();
    }
}
