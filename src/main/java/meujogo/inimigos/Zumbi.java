package meujogo;
import br.edu.ifpb.jogos.base.Cor;

public class Zumbi extends Inimigo {
    private double x;
    private double y;

    // Construtor
    public Zumbi(double x, double y) {
        super(x, y, 40.0, 40.0, 80, 15, 100.0, 5);
    }
    @Override
    public Cor getCor() { return Cor.VERDE; }
}
