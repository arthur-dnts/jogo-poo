package meujogo;

// Estado acumulado dos efeitos das cartas. Uma instância por partida. 
public class Modificadores {
    public static final double VELOCIDADE_BASE = 260;
    public static final double PROTECAO_BASE = 1.5;
    public static final double DANO_BASE = 1000;
    public static final double INTERVALO_BASE = 1.0;
    public static final int VIDA_MAXIMA_BASE = 100;

    private double multiplicadorVelocidade = 1.0;
    private double duracaoProtecao = PROTECAO_BASE;
    private double bonusDano = 0;
    private double multiplicadorDano = 1.0;
    private double multiplicadorRecarga = 1.0;
    private int vidaMaxima = VIDA_MAXIMA_BASE;
    private boolean segundaChance = false;
    private boolean jaReviveu = false;
    private boolean pactoAtivo = false;

    // Comprados durante a onda atual, aplicados na próxima
    private double moedasProximaOnda = 1.0;
    private double velocidadeInimigosProximaOnda = 1.0;
    private int reducaoInimigosProximaOnda = 0;
    private BonificacaoOnda bonificacaoAtiva = BonificacaoOnda.neutra();

    // Valores efetivos consumidos por Jogador, Golpe e Nivel
    public double getVelocidade() { return VELOCIDADE_BASE * multiplicadorVelocidade; }
    public double getDuracaoProtecao() { return duracaoProtecao; }
    public double getDano() { return (DANO_BASE + bonusDano) * multiplicadorDano; }
    public double getIntervalo() { return INTERVALO_BASE * multiplicadorRecarga; }
    public int getVidaMaxima() { return vidaMaxima; }
    public boolean temSegundaChance() { return segundaChance && !jaReviveu; }
    public boolean temPacto() { return pactoAtivo; }
    public BonificacaoOnda getBonificacaoAtiva() { return bonificacaoAtiva; }

    // Efeitos permanentes
    public void aumentarVelocidade(double fator) {
        multiplicadorVelocidade *= validarFator(fator);
    }

    public void aumentarProtecao(double segundos) {
        if (!Double.isFinite(segundos) || segundos <= 0) {
            throw new IllegalArgumentException("O aumento de proteção deve ser positivo.");
        }
        duracaoProtecao += segundos;
    }

    public void aumentarDanoFixo(int quantia) {
        if (quantia <= 0) {
            throw new IllegalArgumentException("O bônus de dano deve ser positivo.");
        }
        bonusDano += quantia;
    }

    public void aumentarDanoPercentual(double fator) {
        multiplicadorDano *= validarFator(fator);
    }

    public void reduzirRecarga(double fator) {
        multiplicadorRecarga *= validarFator(fator);
    }

    public void aumentarVidaMaxima(int quantia) {
        if (quantia <= 0) {
            throw new IllegalArgumentException("O bônus de vida deve ser positivo.");
        }
        vidaMaxima += quantia;
    }

    public void reduzirVidaMaximaPercentual(double fator) {
        vidaMaxima = Math.max(1, (int) Math.round(vidaMaxima * validarFator(fator)));
    }

    public void ativarSegundaChance() {
        segundaChance = true;
    }

    public boolean consumirSegundaChance() {
        if (!temSegundaChance()) {
            return false;
        }
        jaReviveu = true;
        return true;
    }

    public void registrarPacto() {
        pactoAtivo = true;
    }

    // Efeitos da próxima onda
    public void aumentarMoedasProximaOnda(double fator) {
        moedasProximaOnda *= validarFator(fator);
    }

    public void reduzirVelocidadeInimigosProximaOnda(double fator) {
        velocidadeInimigosProximaOnda *= validarFator(fator);
    }

    public void reduzirQuantidadeInimigosProximaOnda(int quantia) {
        if (quantia <= 0) {
            throw new IllegalArgumentException("A redução deve ser positiva.");
        }
        reducaoInimigosProximaOnda += quantia;
    }

    // Promove o que estava pendente a ativo e limpa o pendente. 
    public void prepararProximaOnda() {
        bonificacaoAtiva = new BonificacaoOnda(moedasProximaOnda, velocidadeInimigosProximaOnda, reducaoInimigosProximaOnda);
        moedasProximaOnda = 1.0;
        velocidadeInimigosProximaOnda = 1.0;
        reducaoInimigosProximaOnda = 0;
    }

    private static double validarFator(double fator) {
        if (!Double.isFinite(fator) || fator <= 0) {
            throw new IllegalArgumentException("O fator deve ser finito e positivo.");
        }
        return fator;
    }
}
