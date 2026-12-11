package meujogo;
import br.edu.ifpb.jogos.base.Cor;
import java.util.concurrent.ThreadLocalRandom;
import java.util.ArrayList;
import java.util.List;

public class Nivel {
    private static final int MAX_TENTATIVAS = 50;
    private static final double MARGEM = 4;

    private double distanciaMinima = 200;
    private int nivel = 5;
    private int inimigosQuant = 5;

    // Getters
    public int getNivel() { return nivel; }
    public int getInimigosQuant() { return inimigosQuant; }
    
    // Métodos
    public void avancarNivel() {
        nivel += 1;
        if (nivel % 2 == 0) {
            inimigosQuant += 2;
        }
    }

    public void resetarNivel() {
        nivel = 1;
        inimigosQuant = 5;
    }

    // Spawna inimigos em um range de 200px de distância do jogador
    public List<Inimigo> criarInimigos(Jogador jogador) {
        return criarInimigos(jogador, BonificacaoOnda.neutra());
    }

    public List<Inimigo> criarInimigos(Jogador jogador, BonificacaoOnda bonificacao) {
        List<Inimigo> inimigos = new ArrayList<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        
        double jogadorX = jogador.getX() + jogador.getTamanho() / 2.0;
        double jogadorY = jogador.getY() + jogador.getTamanho() / 2.0;

        int quantidade = Math.max(1, inimigosQuant - bonificacao.getReducaoQuantidade());
        for (int i = 0; i < quantidade; i++) {
            Inimigo inimigo;
            if (nivel >= 5 && i % 5 == 0) {
                inimigo = new Tanque(0, 0);
            } else if (nivel >= 3 && i % 3 == 0) {
                inimigo = new Corredor(0, 0);
            } else {
                inimigo = new Zumbi(0, 0);
            }

            double x = 0;
            double y = 0;
            for (int tentativa = 0; tentativa < MAX_TENTATIVAS; tentativa++) {
                x = random.nextDouble(0, 960 - inimigo.getLargura());
                y = random.nextDouble(110, 600 - inimigo.getAltura());
                if (posicaoDisponivel(x, y, inimigo.getLargura(), inimigo.getAltura(),
                        jogadorX, jogadorY, inimigos)) {
                    break;
                }
            }
            inimigo.posicionar(x, y);
            inimigo.setVelocidade(
                    inimigo.getVelocidade() * bonificacao.getMultiplicadorVelocidadeInimigos());
            inimigos.add(inimigo);
        }
        return inimigos;
    }

    // Exige distância do jogador e separação dos inimigos já posicionados.
    private boolean posicaoDisponivel(double x, double y, double largura, double altura, double jogadorX, double jogadorY, List<Inimigo> existentes) {
        if (Math.hypot(x + largura / 2.0 - jogadorX, y + altura / 2.0 - jogadorY)
                < distanciaMinima) {
            return false;
        }
        for (Inimigo outro : existentes) {
            if (x < outro.getX() + outro.getLargura() + MARGEM
                && x + largura + MARGEM > outro.getX()
                && y < outro.getY() + outro.getAltura() + MARGEM
                && y + altura + MARGEM > outro.getY()) {
                return false;
            }
        }
        return true;
    }
}
