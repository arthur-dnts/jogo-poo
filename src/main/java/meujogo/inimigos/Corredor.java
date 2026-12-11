package meujogo;
import br.edu.ifpb.jogos.base.Cor;

public class Corredor extends Inimigo {
    private double x;
    private double y;

    // Construtor
    public Corredor(double x, double y) {
        super(x, y, 30.0, 30.0, 50, 25, 150.0, 10);
    }
    @Override
    public Cor getCor() { return Cor.AMARELO; }
}
