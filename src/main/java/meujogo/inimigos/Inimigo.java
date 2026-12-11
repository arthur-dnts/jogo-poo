package meujogo;
import br.edu.ifpb.jogos.base.Cor;
import java.util.List;

public abstract class Inimigo {
    private double x;
    private double y;    
    private double largura;
    private double altura;
    private int vida;
    private int dano;
    private double velocidade;
    private int moedas;

    // Construtor
    public Inimigo(double x, double y, double largura, double altura, int vida, int dano, double velocidade, int moedas) {
        // Checagem dos argumentos com throw
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("A posição inicial presisa ser finita.");
        }
        if (!Double.isFinite(largura) || !Double.isFinite(altura) || largura <= 0 || altura <= 0) {
            throw new IllegalArgumentException("Largura e altura devem ser positivas.");
        }
        if (vida <= 0 || dano <= 0) {
            throw new IllegalArgumentException("Um inimigo precisa nascer com vida e dano positivos.");
        }
        if (!Double.isFinite(velocidade) || velocidade < 0) {
            throw new IllegalArgumentException("A velocidade deve ser finita e não negativa.");
        }
        if (moedas <= 0) {
            throw new IllegalArgumentException("Os moedas devem ser positivos.");
        }
        this.x = x;
        this.y = y;
        this.largura = largura;
        this.altura = altura;
        this.vida = vida;
        this.dano = dano;
        this.velocidade = velocidade;
        this.moedas = moedas;
    }
 
    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public double getLargura() { return largura; }
    public double getAltura() { return altura; }
    public boolean estaVivo() { return vida > 0; }
    public int getDano() { return dano; }
    public int getMoedas() { return moedas; }
    public double getVelocidade() { return velocidade; }
    public abstract Cor getCor();

    // Métodos
    public void setVelocidade(double velocidade) {
        if (!Double.isFinite(velocidade) || velocidade < 0) {
            throw new IllegalArgumentException("A velocidade deve ser finita e não negativa.");
        }
        this.velocidade = velocidade;
    }

    protected void posicionar(double x, double y) {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("A posição precisa ser finita.");
        }
        this.x = x;
        this.y = y;
    }

    // Move desde que não sobreponha outro inimigo; tenta escorregar nos eixos.
    public boolean tentarMover(double dx, double dy, List<Inimigo> inimigos) {
        if (!Double.isFinite(dx) || !Double.isFinite(dy) || inimigos == null) {
            throw new IllegalArgumentException("Movimento e lista de inimigos devem ser válidos.");
        }
        if (podeOcupar(x + dx, y + dy, inimigos)) {
            posicionar(x + dx, y + dy);
            return true;
        }
        if (dx != 0 && podeOcupar(x + dx, y, inimigos)) {
            posicionar(x + dx, y);
            return true;
        }
        if (dy != 0 && podeOcupar(x, y + dy, inimigos)) {
            posicionar(x, y + dy);
            return true;
        }
        return false;
    }

    private boolean podeOcupar(double novoX, double novoY, List<Inimigo> inimigos) {
        for (Inimigo outro : inimigos) {
            if (outro == this || !outro.estaVivo()) {
                continue;
            }
            if (sobrepoe(novoX, novoY, largura, altura,
                         outro.x, outro.y, outro.largura, outro.altura)) {
                return false;
            }
        }
        return true;
    }

    // Verdadeiro quando os retângulos se intersectam (bordas encostadas não contam).
    private static boolean sobrepoe(double ax, double ay, double al, double ah,
                                    double bx, double by, double bl, double bh) {
        return ax < bx + bl && ax + al > bx
            && ay < by + bh && ay + ah > by;
    }

    public void perseguir(Jogador jogador, double segundos) {
        perseguir(jogador, segundos, List.of());
    }

    public void perseguir(Jogador jogador, double segundos, List<Inimigo> inimigos) {
        // Checagem dos argumentos com throw
        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }
        if (inimigos == null) {
            throw new IllegalArgumentException("A lista de inimigos não pode ser nula.");
        }
        if (!Double.isFinite(segundos) || segundos < 0) {
            throw new IllegalArgumentException("O tempo decorrido deve ser finito e não negativo.");
        }
        double alvoX = jogador.getCentroX();
        double alvoY = jogador.getCentroY();
        double inimigoX = x + largura / 2.0;
        double inimigoY = y + altura / 2.0;

        double dx = alvoX - inimigoX;
        double dy = alvoY - inimigoY;
        double distancia = Math.hypot(dx, dy);

        if (distancia < 0.001) { return; } // Evita dividir por 0 quando em cima do jogador

        double passo = Math.min(velocidade * segundos, distancia);
        tentarMover(dx / distancia * passo, dy / distancia * passo, inimigos);
    }

    public boolean colidiuCom(Jogador jogador) {
        // Checagem do argumento com throw
        if (jogador == null) {
            throw new IllegalArgumentException("O jogador não pode ser nulo.");
        }
        return sobrepoe(x, y, largura, altura,
                jogador.getX(), jogador.getY(), jogador.getTamanho(), jogador.getTamanho());
    }

    public void receberDano(Golpe golpe) {
        // Checagem do argumento com throw
        if (golpe == null) {
            throw new IllegalArgumentException("O golpe não pode ser nulo.");
        }
        if (!estaVivo()) { return; }
        vida -= golpe.getDano();
        if (vida <= 0) {
            vida = 0;
        }
    }
}
