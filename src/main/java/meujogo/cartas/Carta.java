package meujogo;

// Contrato de uma carta de powerup. 
public interface Carta {
    String getNome();
    String getDescricao();
    int getCusto();

    // Aplica o efeito. Cada carta altera somente Jogador e/ou Modificadores.
    void aplicar(Jogador jogador, Modificadores modificadores);

    // Permite cartas únicas por partida, como Segunda chance e Pacto.
    default boolean podeComprar(Jogador jogador, Modificadores modificadores) {
        return true;
    }
}
