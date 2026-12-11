package meujogo;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InimigoTest {
    @Test
    void movimentoQueSobrepoeERecusado() {
        Inimigo primeiro = new Zumbi(100, 200);
        Inimigo segundo = new Zumbi(150, 200);
        List<Inimigo> inimigos = new ArrayList<>(List.of(primeiro, segundo));

        boolean moveu = primeiro.tentarMover(30, 0, inimigos);

        assertFalse(moveu);
        assertEquals(100, primeiro.getX(), 0.001);
        assertEquals(200, primeiro.getY(), 0.001);
    }

    @Test
    void bloqueioNoXDeslizaNoY() {
        Inimigo primeiro = new Zumbi(100, 200);
        Inimigo segundo = new Zumbi(150, 200);
        List<Inimigo> inimigos = new ArrayList<>(List.of(primeiro, segundo));

        boolean moveu = primeiro.tentarMover(30, -20, inimigos);

        assertTrue(moveu);
        assertEquals(100, primeiro.getX(), 0.001); // X bloqueado
        assertEquals(180, primeiro.getY(), 0.001); // Y livre
        assertFalse(sobrepoe(primeiro, segundo));
    }

    @Test
    void perseguirNaoSobrepoeOutroInimigo() {
        Jogador jogador = new Jogador();
        Inimigo primeiro = new Zumbi(400, 300);
        Inimigo segundo = new Zumbi(450, 300);
        primeiro.setVelocidade(20);
        segundo.setVelocidade(20);
        List<Inimigo> inimigos = new ArrayList<>(List.of(primeiro, segundo));

        primeiro.perseguir(jogador, 1.0, inimigos);

        assertFalse(sobrepoe(primeiro, segundo));
    }

    @Test
    void spawnSeparaInimigosERespeitaDistanciaDoJogador() {
        Jogador jogador = new Jogador();
        List<Inimigo> inimigos = new Nivel().criarInimigos(jogador);

        assertEquals(5, inimigos.size());
        double jogadorX = jogador.getCentroX();
        double jogadorY = jogador.getCentroY();
        for (int i = 0; i < inimigos.size(); i++) {
            Inimigo inimigo = inimigos.get(i);
            double distancia = Math.hypot(
                    inimigo.getX() + inimigo.getLargura() / 2.0 - jogadorX,
                    inimigo.getY() + inimigo.getAltura() / 2.0 - jogadorY);
            assertTrue(distancia >= 200, "inimigo spawnou perto do jogador: " + distancia);

            for (int j = i + 1; j < inimigos.size(); j++) {
                assertFalse(sobrepoe(inimigo, inimigos.get(j)), "inimigos spawnou sobrepostos");
            }
        }
    }

    private static boolean sobrepoe(Inimigo a, Inimigo b) {
        return a.getX() < b.getX() + b.getLargura()
            && a.getX() + a.getLargura() > b.getX()
            && a.getY() < b.getY() + b.getAltura()
            && a.getY() + a.getAltura() > b.getY();
    }
}
