package meujogo;

import br.edu.ifpb.jogos.base.Entrada;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartasTest {
    @Test
    void curaNaoUltrapassaVidaMaxima() {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);
        darMoedas(jogador, 60); // 300 moedas acima do saldo inicial
        int moedasAntes = jogador.getMoedasAcumuladas();

        assertEquals(LojaDeCartas.ResultadoCompra.COMPRADA,
                new LojaDeCartas().comprar("cura", jogador, modificadores));
        assertEquals(100, jogador.getVida());
        assertEquals(moedasAntes - 250, jogador.getMoedasAcumuladas());
    }

    @Test
    void efeitosPermanentesAcumulam() {
        Modificadores modificadores = new Modificadores();
        modificadores.aumentarVelocidade(1.10);
        modificadores.aumentarVelocidade(1.10);
        assertEquals(260 * 1.21, modificadores.getVelocidade(), 0.001);

        modificadores.aumentarDanoFixo(10);
        modificadores.aumentarDanoPercentual(1.50);
        assertEquals(90, modificadores.getDano(), 0.001);

        modificadores.reduzirRecarga(0.90);
        assertEquals(0.90, modificadores.getIntervalo(), 0.001);
    }

    @Test
    void pactoReduzVidaMaximaEClampaVidaAtual() {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);

        new CartaPacto().aplicar(jogador, modificadores);

        assertEquals(50, modificadores.getVidaMaxima());
        assertEquals(50, jogador.getVida());
        assertEquals(75, modificadores.getDano(), 0.001);
    }

    @Test
    void vidaMaximaDáCuraParcialRespeitandoOTeto() {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);

        new CartaVidaMaxima().aplicar(jogador, modificadores);

        assertEquals(120, modificadores.getVidaMaxima());
        assertEquals(110, jogador.getVida());
    }

    @Test
    void segundaChanceReviveUmaVezComMetadeDaVida() {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);
        LojaDeCartas loja = new LojaDeCartas();
        darMoedas(jogador, 100); // 500 moedas

        assertEquals(LojaDeCartas.ResultadoCompra.COMPRADA,
                loja.comprar("segundaChance", jogador, modificadores));
        assertEquals(LojaDeCartas.ResultadoCompra.INDISPONIVEL,
                loja.comprar("segundaChance", jogador, modificadores));

        Inimigo tanque = new Tanque(0, 0);
        jogador.receberDano(tanque);
        assertEquals(50, jogador.getVida());

        jogador.atualizar(2.0); // a proteção expira
        jogador.receberDano(tanque);
        assertEquals(50, jogador.getVida());
        assertTrue(jogador.estaVivo());

        jogador.atualizar(2.0);
        jogador.receberDano(tanque);
        assertEquals(0, jogador.getVida());
    }

    @Test
    void efeitosDeOndaValemApenasParaProximaOnda() {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);
        LojaDeCartas loja = new LojaDeCartas();
        darMoedas(jogador, 115); // 575 = 125 + 300 + 150

        assertEquals(LojaDeCartas.ResultadoCompra.COMPRADA,
                loja.comprar("lentidao", jogador, modificadores));
        assertEquals(LojaDeCartas.ResultadoCompra.COMPRADA,
                loja.comprar("calmaria", jogador, modificadores));
        assertEquals(LojaDeCartas.ResultadoCompra.COMPRADA,
                loja.comprar("ganancia", jogador, modificadores));
        assertEquals(0, jogador.getMoedasAcumuladas());

        modificadores.prepararProximaOnda();
        BonificacaoOnda bonificacao = modificadores.getBonificacaoAtiva();
        assertEquals(1.25, bonificacao.getMultiplicadorMoedas(), 0.001);
        assertEquals(0.90, bonificacao.getMultiplicadorVelocidadeInimigos(), 0.001);
        assertEquals(10, bonificacao.getReducaoQuantidade());

        Nivel nivel = new Nivel();
        nivel.resetarNivel(); // valores de teste: nível 1
        List<Inimigo> inimigos = nivel.criarInimigos(jogador, bonificacao);
        assertEquals(1, inimigos.size()); // max(1, 5 - 10)
        assertEquals(90, inimigos.get(0).getVelocidade(), 0.001);

        int moedasAntesDaGanancia = jogador.getMoedasAcumuladas();
        jogador.receberMoedas(new Zumbi(0, 0));
        assertEquals(moedasAntesDaGanancia + 6, jogador.getMoedasAcumuladas()); // arredonda(5 * 1,25)

        modificadores.prepararProximaOnda();
        assertEquals(1.0, modificadores.getBonificacaoAtiva().getMultiplicadorMoedas(), 0.001);
    }

    @Test
    void compraSemMoedasNaoAplicaEfeito() throws Exception {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);
        esvaziarMoedas(jogador);

        assertEquals(LojaDeCartas.ResultadoCompra.SEM_MOEDAS,
                new LojaDeCartas().comprar("vidaMaxima", jogador, modificadores));
        assertEquals(100, jogador.getVida());
        assertEquals(100, modificadores.getVidaMaxima());
    }

    @Test
    void lojaAbreNoNivelCincoEPausaAPartida() throws Exception {
        MeuJogo jogo = new MeuJogo();
        Nivel nivel = new Nivel();
        while (nivel.getNivel() < 5) {
            nivel.avancarNivel(); // garante nível 5 para o teste
        }
        setCampo(jogo, "nivel", nivel);
        setCampo(jogo, "inimigos", new ArrayList<Inimigo>());
        Jogador jogador = (Jogador) lerCampo(jogo, "jogador");
        darMoedas(jogador, 100); // qualquer carta sorteada é pagável
        int moedasAntes = jogador.getMoedasAcumuladas();

        Entrada direita = entrada(false, true);
        jogo.atualizar(0.5, direita); // abre a loja e sortea as cartas

        assertEquals(3, ((List<?>) lerCampo(jogo, "ofertas")).size());
        double x = jogador.getX();
        double vida = jogador.getVida();
        jogo.atualizar(1.0, direita);

        assertEquals("COMPRA", lerCampo(jogo, "estado").toString());
        assertEquals(x, jogador.getX(), 0.001);
        assertEquals(vida, jogador.getVida(), 0.001);
        assertEquals(5, ((Nivel) lerCampo(jogo, "nivel")).getNivel());
        assertEquals(1, lerCampo(jogo, "selecionado")); // A/D e setas alternam

        jogo.atualizar(0.016, entrada(true, false)); // Enter compra e avança

        assertEquals("JOGANDO", lerCampo(jogo, "estado").toString());
        assertEquals(6, ((Nivel) lerCampo(jogo, "nivel")).getNivel());
        assertFalse(((List<?>) lerCampo(jogo, "inimigos")).isEmpty());
        assertTrue(jogador.getMoedasAcumuladas() < moedasAntes);
    }

    @Test
    void sorteioTresCartasDistintasSemRepeticao() {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);
        LojaDeCartas loja = new LojaDeCartas();

        for (int i = 0; i < 20; i++) {
            List<LojaDeCartas.Oferta> sorteadas = loja.sortear(3, jogador, modificadores);
            assertEquals(3, sorteadas.size());
            assertEquals(3, sorteadas.stream().map(LojaDeCartas.Oferta::id).distinct().count());
        }
    }

    @Test
    void sorteioIgnoraCartasJaAdquiridas() {
        Modificadores modificadores = new Modificadores();
        Jogador jogador = new Jogador(modificadores);
        LojaDeCartas loja = new LojaDeCartas();
        darMoedas(jogador, 50); // 250 moedas

        assertEquals(LojaDeCartas.ResultadoCompra.COMPRADA,
                loja.comprar("pacto", jogador, modificadores));
        for (int i = 0; i < 20; i++) {
            for (LojaDeCartas.Oferta oferta : loja.sortear(3, jogador, modificadores)) {
                assertNotEquals("pacto", oferta.id());
            }
        }
    }

    @Test
    void jogadorComVidaZeroReiniciaAPartida() throws Exception {
        MeuJogo jogo = new MeuJogo();
        Jogador jogador = (Jogador) lerCampo(jogo, "jogador");

        jogador.receberDano(new Tanque(0, 0));
        jogador.atualizar(2.0); // proteção expira
        jogador.receberDano(new Tanque(0, 0));
        assertEquals(0, jogador.getVida());

        jogo.atualizar(0.016, entrada(false, false));

        Jogador novoJogador = (Jogador) lerCampo(jogo, "jogador");
        assertTrue(novoJogador != jogador);
        assertEquals(100, novoJogador.getVida());
        assertTrue(novoJogador.estaVivo());
    }

    private static void esvaziarMoedas(Jogador jogador) throws Exception {
        Field campo = Jogador.class.getDeclaredField("moedasAcumuladas");
        campo.setAccessible(true);
        campo.setInt(jogador, 0);
    }

    private static void darMoedas(Jogador jogador, int quantidadeDeZumbis) {
        Inimigo zumbi = new Zumbi(0, 0);
        for (int i = 0; i < quantidadeDeZumbis; i++) {
            jogador.receberMoedas(zumbi);
        }
    }

    private static Entrada entrada(boolean confirmou, boolean direita) {
        return new Entrada() {
            @Override public boolean esquerda() { return false; }
            @Override public boolean direita() { return direita; }
            @Override public boolean cima() { return false; }
            @Override public boolean baixo() { return false; }
            @Override public boolean acao() { return false; }
            @Override public boolean confirmou() { return confirmou; }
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
