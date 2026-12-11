package meujogo;

import br.edu.ifpb.jogos.base.Cor;
import br.edu.ifpb.jogos.base.Entrada;
import br.edu.ifpb.jogos.base.Jogo;
import br.edu.ifpb.jogos.base.Tela;
import java.util.ArrayList;
import java.util.List;

public class MeuJogo implements Jogo {
    private enum Estado { JOGANDO, COMPRA }

    private static final int CARTAS_NO_MENU = 3;
    private static final double LARGURA_CARTA = 280;
    private static final double ALTURA_CARTA = 250;
    private static final double ESPACO = 20;
    private static final double X_INICIAL = 40;
    private static final double Y_INICIAL = 230;

    private final LojaDeCartas loja = new LojaDeCartas();
    private List<LojaDeCartas.Oferta> ofertas = List.of();

    private Modificadores modificadores;
    private Jogador jogador;
    private Nivel nivel;
    private List<Inimigo> inimigos;
    private Golpe golpe;
    private Estado estado;

    private int selecionado = 0;
    private double tempoNavegacao = 0;
    private String aviso = "";

    public MeuJogo() {
        reiniciar();
    }

    private void reiniciar() {
        modificadores = new Modificadores();
        jogador = new Jogador(modificadores);
        nivel = new Nivel();
        golpe = new Golpe(Modificadores.INTERVALO_BASE, 0.1, 50, modificadores);
        selecionado = 0;
        tempoNavegacao = 0;
        aviso = "";
        estado = Estado.JOGANDO;
        iniciarOnda();
    }

    // Chamado depois da loja: promove os efeitos pendentes e cria a onda.
    private void iniciarOnda() {
        modificadores.prepararProximaOnda();
        inimigos = new ArrayList<>(nivel.criarInimigos(jogador, modificadores.getBonificacaoAtiva()));
    }

    @Override
    public String getTitulo() {
        return "Zombie Survivors";
    }

    @Override
    public void atualizar(double segundos, Entrada entrada) {
        try {
            atualizarPartida(segundos, entrada);
        } catch (IllegalArgumentException | IllegalStateException e) {
            avisarErro("atualizar a partida", e);
        }
    }

    private void atualizarPartida(double segundos, Entrada entrada) {
        if (entrada.reiniciou() || !jogador.estaVivo()) {
            reiniciar();
            return;
        }

        // Pausa real: neste ramo nenhum estado da partida é tocado.
        if (estado == Estado.COMPRA) {
            atualizarCompra(segundos, entrada);
            return;
        }

        if (inimigos.isEmpty()) {
            if (nivel.getNivel() % 5 == 0) {
                abrirCompra();
                return;
            }
            nivel.avancarNivel();
            iniciarOnda();
        }

        int horizontal = 0;
        int vertical = 0;
        if (entrada.esquerda()) { horizontal--; }
        if (entrada.direita()) { horizontal++; }
        if (entrada.baixo()) { vertical--; }
        if (entrada.cima()) { vertical++; }

        jogador.mover(horizontal, vertical, segundos);

        golpe.atualizar(segundos);
        if (entrada.confirmou()) {
            golpe.tentarGolpear(jogador.getCentroX(), jogador.getCentroY(),
                    jogador.getDirX(), jogador.getDirY());
            for (Inimigo inimigo : inimigos) {
                if (inimigo.estaVivo() && foiAtingido(inimigo)) {
                    inimigo.receberDano(golpe);
                    if (!inimigo.estaVivo()) {
                        jogador.receberMoedas(inimigo);
                    }
                }
            }
        }
        inimigos.removeIf(inimigo -> !inimigo.estaVivo()); // inimigo com vida 0 é removido

        for (Inimigo inimigo : inimigos) {
            if (inimigo.colidiuCom(jogador)) {
                jogador.receberDano(inimigo);
            }
            inimigo.perseguir(jogador, segundos, inimigos);
        }
        jogador.atualizar(segundos);
    }

    private void abrirCompra() {
        estado = Estado.COMPRA;
        ofertas = loja.sortear(CARTAS_NO_MENU, jogador, modificadores);
        selecionado = 0;
        tempoNavegacao = 0;
        aviso = "";
    }

    private void atualizarCompra(double segundos, Entrada entrada) {
        // esquerda()/direita() da engine já cobrem também as teclas A e D.
        // Como são teclas mantidas, a navegação usa repetição de 0,18 s.
        tempoNavegacao += segundos;
        int total = ofertas.size();

        if (total > 0 && tempoNavegacao >= 0.18) {
            if (entrada.esquerda()) {
                selecionado = (selecionado + total - 1) % total;
                tempoNavegacao = 0;
                aviso = "";
            } else if (entrada.direita()) {
                selecionado = (selecionado + 1) % total;
                tempoNavegacao = 0;
                aviso = "";
            }
        }

        if (!entrada.confirmou()) {
            return;
        }

        if (total == 0) {
            nivel.avancarNivel();
            iniciarOnda();
            estado = Estado.JOGANDO;
            return;
        }

        LojaDeCartas.ResultadoCompra resultado = loja.comprar(
                ofertas.get(selecionado).id(), jogador, modificadores);
        if (resultado != LojaDeCartas.ResultadoCompra.COMPRADA) {
            aviso = resultado == LojaDeCartas.ResultadoCompra.SEM_MOEDAS
                    ? "Moedas insuficientes."
                    : "Carta já adquirida nesta partida.";
            return; // sem moedas, o menu permanece aberto e a partida continua pausada
        }

        nivel.avancarNivel();
        iniciarOnda();
        estado = Estado.JOGANDO;
    }

    private boolean foiAtingido(Inimigo inimigo) {
        double centroX = inimigo.getX() + inimigo.getLargura() / 2.0;
        double centroY = inimigo.getY() + inimigo.getAltura() / 2.0;
        double raio = Math.max(inimigo.getLargura(), inimigo.getAltura()) / 2.0;
        return golpe.atinge(centroX, centroY, raio);
    }

    @Override
    public void desenhar(Tela tela) {
        try {
            desenharCena(tela);
        } catch (IllegalArgumentException | IllegalStateException e) {
            avisarErro("desenhar a tela", e);
        }
    }

    private void desenharCena(Tela tela) {
        desenharPartida(tela);
        if (estado == Estado.COMPRA) {
            desenharCompra(tela);
        }
    }

    // Desenho original da partida, sem alterações de conteúdo.
    private void desenharPartida(Tela tela) {
        // Header
        tela.retangulo(0, 0, Tela.LARGURA, Tela.ALTURA, Cor.FUNDO);
        tela.texto("Zombie Survivors", 40, 670, 2, Cor.BRANCO);
        tela.texto("MOEDAS", 450, 670, 1.5, Cor.CINZA);
        tela.texto("" + jogador.getMoedasAcumuladas(), 590, 670, 1.5, Cor.AMARELO);
        tela.texto("VIDA", 680, 670, 1.5, Cor.CINZA);
        tela.texto(jogador.getVida() + "/" + jogador.getVidaMaxima(), 770, 670, 1.5, Cor.VERMELHO);

        // Golpe (por baixo do jogador), jogador e inimigos
        desenharGolpe(tela);
        tela.retangulo(jogador.getX(), jogador.getY(), jogador.getTamanho(), jogador.getTamanho(), Cor.AZUL);
        for (Inimigo inimigo : inimigos) {
            tela.retangulo(inimigo.getX(), inimigo.getY(), inimigo.getLargura(), inimigo.getAltura(), inimigo.getCor());
        }

        // Footer
        tela.texto(textoDoGolpe(), 40, 100, 1, Cor.BRANCO);
        tela.texto("SETAS / WASD: mover     ENTER: golpe     R: reiniciar", 40, 75, 1, Cor.CINZA);
        tela.texto("Nível: ", 800, 100, 1, Cor.CINZA);
        tela.texto("" + nivel.getNivel(), 870, 100, 1, Cor.BRANCO);
        tela.texto("F11: tela cheia     ESC: sair", 40, 40, 1, Cor.CINZA);
    }

    // Painel da loja: 3 cartas sorteadas lado a lado.
    private void desenharCompra(Tela tela) {
        tela.retangulo(0, 110, Tela.LARGURA, 490, Cor.FUNDO);

        for (int i = 0; i < ofertas.size(); i++) {
            double x = X_INICIAL + i * (LARGURA_CARTA + ESPACO);
            double y = Y_INICIAL;

            tela.retangulo(x, y, LARGURA_CARTA, ALTURA_CARTA, Cor.AZUL);
            if (i == selecionado) {
                contorno(tela, x, y, LARGURA_CARTA, ALTURA_CARTA, Cor.VERMELHO);
            }

            Carta carta = ofertas.get(i).carta();
            tela.texto(carta.getNome(), x + 16, y + 210, 1.1, Cor.FUNDO);
            tela.texto(carta.getCusto() + " moedas", x + 16, y + 174, 1.0, Cor.AMARELO);
            List<String> linhas = quebrarLinhas(carta.getDescricao(), 30);
            for (int l = 0; l < linhas.size(); l++) {
                tela.texto(linhas.get(l), x + 16, y + 135 - l * 22, 0.85, Cor.BRANCO);
            }
        }

        tela.texto(aviso, 40, 180, 1, Cor.AMARELO);
        tela.texto("SETAS / A-D: escolher    ENTER: comprar    R: reiniciar",
                40, 140, 1, Cor.CINZA);
    }

    private void contorno(Tela tela, double x, double y, double largura, double altura, Cor cor) {
        double espessura = 3;
        tela.retangulo(x, y, largura, espessura, cor);
        tela.retangulo(x, y + altura - espessura, largura, espessura, cor);
        tela.retangulo(x, y, espessura, altura, cor);
        tela.retangulo(x + largura - espessura, y, espessura, altura, cor);
    }

    private List<String> quebrarLinhas(String texto, int limite) {
        List<String> linhas = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (String palavra : texto.split(" ")) {
            if (atual.length() + palavra.length() + 1 > limite && atual.length() > 0) {
                linhas.add(atual.toString());
                atual.setLength(0);
            }
            if (atual.length() > 0) {
                atual.append(' ');
            }
            atual.append(palavra);
        }
        if (atual.length() > 0) {
            linhas.add(atual.toString());
        }
        return linhas;
    }

    // Avisa no console sem encerrar a partida nem repetir um stack trace a cada quadro.
    private static void avisarErro(String operacao, RuntimeException erro) {
        System.err.println("[MeuJogo] Falha ao " + operacao + ": "
                + erro.getClass().getSimpleName() + ": " + erro.getMessage());
    }

    private String textoDoGolpe() {
        if (golpe.isPronto()) {
            return "GOLPE: PRONTO";
        }
        return String.format("GOLPE: RECARGA %.1f s", golpe.getRecarga());
    }

    private void desenharGolpe(Tela tela) {
        if (!golpe.isAtivo()) {
            return;
        }
        int fatias = 12; // o semicírculo vira um leque de 12 triângulos de 15 graus
        double base = Math.atan2(golpe.getDirY(), golpe.getDirX());
        double ox = golpe.getOrigemX();
        double oy = golpe.getOrigemY();
        double r = golpe.getAlcance();
        for (int i = 0; i < fatias; i++) {
            double a1 = base - Math.PI / 2 + Math.PI * i / fatias;
            double a2 = base - Math.PI / 2 + Math.PI * (i + 1) / fatias;
            tela.triangulo(ox, oy,
                    ox + r * Math.cos(a1), oy + r * Math.sin(a1),
                    ox + r * Math.cos(a2), oy + r * Math.sin(a2),
                    Cor.LARANJA);
        }
    }
}
