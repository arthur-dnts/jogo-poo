package meujogo;

import java.util.Objects;

// Base opcional: centraliza nome, descrição, custo e suas validações.
public abstract class CartaAbstrata implements Carta {
    private final String nome;
    private final String descricao;
    private final int custo;

    protected CartaAbstrata(String nome, String descricao, int custo) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("A carta precisa de um nome.");
        }
        if (custo <= 0) {
            throw new IllegalArgumentException("O custo deve ser positivo.");
        }
        this.nome = nome;
        this.descricao = Objects.requireNonNull(descricao, "Descrição obrigatória.");
        this.custo = custo;
    }

    @Override
    public final String getNome() { return nome; }

    @Override
    public final String getDescricao() { return descricao; }

    @Override
    public final int getCusto() { return custo; }
}
