package meujogo;

public class Jogador {
    private double x = 460;
    private double y = 340;
    private double dirX = 1;
    private double dirY = 0;
    private double protecao;
    private int vida;
    private int moedasAcumuladas = 1000;
    private final Modificadores modificadores;

    public Jogador() {
        this(new Modificadores());
    }

    public Jogador(Modificadores modificadores) {
        if (modificadores == null) {
            throw new IllegalArgumentException("Os modificadores não podem ser nulos.");
        }
        this.modificadores = modificadores;
        this.vida = modificadores.getVidaMaxima();
    }

    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public int getTamanho() { return 40; }
    public double getCentroX() { return x + getTamanho() / 2.0; }
    public double getCentroY() { return y + getTamanho() / 2.0; }
    public double getDirX() { return dirX; }
    public double getDirY() { return dirY; }
    public int getVida() { return vida; }
    public int getVidaMaxima() { return modificadores.getVidaMaxima(); }
    public int getMoedasAcumuladas() { return moedasAcumuladas; }
    public boolean estaVivo() { return vida > 0; }

    // Métodos
    public void atualizar(double segundos) {
        // Checagem do argumento com throw
        if (!Double.isFinite(segundos) || segundos < 0) {
            throw new IllegalArgumentException("O tempo decorrido deve ser finito e não negativo.");
        }
        protecao = Math.max(0, protecao - segundos);
    }

    public void mover(int horizontal, int vertical, double segundos) {
        // Checagem dos argumentos com throw
        if (horizontal < -1 || horizontal > 1 || vertical < -1 || vertical > 1) {
            throw new IllegalArgumentException("Os valores de movimento horizontal e vertical devem estar dentro do intervalo de -1 a 1.");
        }
        if (!Double.isFinite(segundos) || segundos < 0) {
            throw new IllegalArgumentException("O tempo decorrido deve ser finito e não negativo.");
        }
        if (horizontal != 0 || vertical != 0) {
            double norma = Math.hypot(horizontal, vertical);
            dirX = horizontal / norma;
            dirY = vertical / norma;
        }
        double velocidade = modificadores.getVelocidade();
        x += horizontal * velocidade * segundos;
        y += vertical * velocidade * segundos;
        x = Math.max(0, Math.min(960 - getTamanho(), x));
        y = Math.max(110, Math.min(600 - getTamanho(), y));
    }

    public void receberDano(Inimigo inimigo) {
        // Checagem do argumento com throw
        if (inimigo == null) {
            throw new IllegalArgumentException("O inimigo não pode ser nulo.");
        }
        if (!estaVivo() || estaProtegido()) {
            return;
        }
        vida -= inimigo.getDano();
        if (vida <= 0) {
            if (modificadores.consumirSegundaChance()) {
                vida = getVidaMaxima() / 2;
            } else {
                vida = 0;
            }
        }
        protecao = modificadores.getDuracaoProtecao();
    }

    public void receberMoedas(Inimigo inimigo) {
        // Checagem do argumento com throw
        if (inimigo == null) {
            throw new IllegalArgumentException("O inimigo não pode ser nulo.");
        }
        double fator = modificadores.getBonificacaoAtiva().getMultiplicadorMoedas();
        moedasAcumuladas += (int) Math.round(inimigo.getMoedas() * fator);
    }

    public void curar(int quantia) {
        if (quantia <= 0) {
            throw new IllegalArgumentException("A cura deve ser positiva.");
        }
        vida = Math.min(getVidaMaxima(), vida + quantia);
    }

    public void limitarVidaAoMaximo() {
        vida = Math.min(vida, getVidaMaxima());
    }

    public boolean podePagar(int custo) {
        return custo >= 0 && moedasAcumuladas >= custo;
    }

    public void pagar(int custo) {
        if (!podePagar(custo)) {
            throw new IllegalStateException("Moedas insuficientes.");
        }
        moedasAcumuladas -= custo;
    }

    public boolean estaProtegido() {
        return protecao > 0;
    }
}
