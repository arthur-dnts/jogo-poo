package meujogo;

public class Golpe {
    private final double intervalo; // tempo mínimo entre dois golpes (recarga), em segundos
    private final double duracao;   // quanto tempo cada golpe permanece ativo, em segundos
    private final double alcance;   // raio do semicírculo
    private final Modificadores modificadores; // null no construtor original
    private double dano = 50;
    private double recarga = 0;     // 0 = pronto para golpear
    private double restante = 0;    // > 0 = golpe ativo
    private double origemX;
    private double origemY;
    private double dirX = 1;
    private double dirY = 0;

    // Construtores
    public Golpe(double intervalo, double duracao, double alcance) {
        this(intervalo, duracao, alcance, null);
    }

    public Golpe(double intervalo, double duracao, double alcance, Modificadores modificadores) {
        if (!Double.isFinite(intervalo) 
            || !Double.isFinite(duracao)
            || !Double.isFinite(alcance)
            || intervalo <= 0 || duracao <= 0
            || alcance <= 0 || duracao > intervalo) {
            throw new IllegalArgumentException("Intervalo, duração e alcance devem ser positivos, e a duração não pode passar do intervalo.");
        }
        this.intervalo = intervalo;
        this.duracao = duracao;
        this.alcance = alcance;
        this.modificadores = modificadores;
    }

    // Getters
    public boolean isAtivo() { return restante > 0; }
    public boolean isPronto() { return recarga == 0; }
    public double getDano() { return modificadores == null ? dano : modificadores.getDano(); }
    public double getRecarga() { return recarga; }
    public double getOrigemX() { return origemX; }
    public double getOrigemY() { return origemY; }
    public double getDirX() { return dirX; }
    public double getDirY() { return dirY; }
    public double getAlcance() { return alcance; }

    public void atualizar(double segundos) {
        if (!Double.isFinite(segundos) || segundos < 0) {
            throw new IllegalArgumentException("O tempo decorrido deve ser finito e não negativo.");
        }
        recarga = Math.max(0, recarga - segundos);
        restante = Math.max(0, restante - segundos);
    }

    private double intervaloEfetivo() {
        return modificadores == null ? intervalo : modificadores.getIntervalo();
    }

    public boolean tentarGolpear(double origemX, double origemY, double dirX, double dirY) {
        double norma = Math.hypot(dirX, dirY);
        if (recarga > 0 || !Double.isFinite(norma) || norma == 0) {
            return false;
        }
        this.origemX = origemX;
        this.origemY = origemY;
        this.dirX = dirX / norma;
        this.dirY = dirY / norma;
        this.recarga = intervaloEfetivo();
        this.restante = duracao;
        return true;
    }

    public boolean atinge(double alvoX, double alvoY, double raioAlvo) {
        if (!isAtivo()) {
            return false;
        }
        double dx = alvoX - origemX;
        double dy = alvoY - origemY;
        boolean dentroDoAlcance = Math.hypot(dx, dy) <= alcance + raioAlvo;
        boolean naFrente = dx * dirX + dy * dirY >= 0;
        return dentroDoAlcance && naFrente;
    }
}
