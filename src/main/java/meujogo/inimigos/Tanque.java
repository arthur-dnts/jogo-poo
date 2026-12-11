package meujogo;
import br.edu.ifpb.jogos.base.Cor;

public class Tanque extends Inimigo {
    private double x;
    private double y;

    // Construtor
    public Tanque(double x, double y) {
        super(x, y, 60.0, 60.0, 175, 50, 70.0, 20);
    }
    @Override
    public Cor getCor() { return Cor.CINZA; }
}
