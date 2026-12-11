package br.edu.ifpb.jogos.base;

public enum Cor {
    FUNDO(0x080F21),
    PAINEL(0x111E35),
    LINHA(0x233650),
    VERMELHO(0xFF667E),
    MARROM(0xB8866B),
    LARANJA(0xFFAD66),
    AMARELO(0xFFE066),
    VERDE(0x66FF7E),
    CIANO(0x62EAD5),
    AZUL(0x5697F5),
    ROXO(0xB388FF),
    BRANCO(0xE6EEF8),
    CINZA(0xAABAD0);

    private final int rgb;

    Cor(int rgb) {
        this.rgb = rgb;
    }

    public int getRgb() {
        return rgb;
    }
}
