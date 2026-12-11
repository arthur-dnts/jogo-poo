package meujogo;

import br.edu.ifpb.jogos.base.Cor;
import br.edu.ifpb.jogos.base.Entrada;
import br.edu.ifpb.jogos.base.Tela;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MeuJogoTest {
    @Test
    void erroNoUpdateNaoEncerraAPartida() throws Exception {
        MeuJogo jogo = new MeuJogo();
        Jogador comFalha = new Jogador() {
            @Override
            public void mover(int horizontal, int vertical, double segundos) {
                throw new IllegalArgumentException("falha de teste no movimento");
            }
        };
        setCampo(jogo, "jogador", comFalha);

        assertDoesNotThrow(() -> jogo.atualizar(0.016, entradaVazia()));
        assertEquals("JOGANDO", lerCampo(jogo, "estado").toString());
    }

    @Test
    void erroNoDesenhoNaoEncerraAPartida() {
        MeuJogo jogo = new MeuJogo();
        Tela comFalha = new Tela() {
            @Override
            public void retangulo(double x, double y, double largura, double altura, Cor cor) {
                throw new IllegalStateException("falha de teste no desenho");
            }

            @Override public void circulo(double x, double y, double raio, Cor cor) { }

            @Override
            public void triangulo(double x1, double y1, double x2, double y2,
                                  double x3, double y3, Cor cor) { }

            @Override
            public void texto(String texto, double x, double y, double escala, Cor cor) { }
        };

        assertDoesNotThrow(() -> jogo.desenhar(comFalha));
    }

    private static Entrada entradaVazia() {
        return new Entrada() {
            @Override public boolean esquerda() { return false; }
            @Override public boolean direita() { return false; }
            @Override public boolean cima() { return false; }
            @Override public boolean baixo() { return false; }
            @Override public boolean acao() { return false; }
            @Override public boolean confirmou() { return false; }
            @Override public boolean pausou() { return false; }
            @Override public boolean reiniciou() { return false; }
        };
    }

    private static Object lerCampo(MeuJogo jogo, String nome) throws Exception {
        Field campo = MeuJogo.class.getDeclaredField(nome);
        campo.setAccessible(true);
        return campo.get(jogo);
    }

    private static void setCampo(MeuJogo jogo, String nome, Object valor) throws Exception {
        Field campo = MeuJogo.class.getDeclaredField(nome);
        campo.setAccessible(true);
        campo.set(jogo, valor);
    }
}
