import java.awt.Color;
import java.awt.Graphics2D;

public class Meteoro {

    private static final int RAIO_PEQUENO = 22;
    private static final int RAIO_GRANDE = 36;
    private static final double VELOCIDADE = 1.2;

    private final double angulo;  // de que lado ele vem
    private double distancia;     // distância até o centro do planeta
    private final boolean grande;

    public Meteoro(double angulo, double distancia, boolean grande) {
        this.angulo = angulo;
        this.distancia = distancia;
        this.grande = grande;
    }

    public boolean isGrande() {
        return grande;
    }

    public int getRaio() {
        return grande ? RAIO_GRANDE : RAIO_PEQUENO;
    }

    public double getAngulo() {
        return angulo;
    }

    // Chega um pouco mais perto do planeta
    public void mover() {
        distancia -= VELOCIDADE;
    }

    public double getDistancia() {
        return distancia;
    }

    public double getX(int centroX) {
        return centroX + Math.cos(angulo) * distancia;
    }

    public double getY(int centroY) {
        return centroY + Math.sin(angulo) * distancia;
    }

    public void desenhar(Graphics2D g2, int centroX, int centroY) {
        Graphics2D pincel = (Graphics2D) g2.create();
        pincel.translate(getX(centroX), getY(centroY));
        pincel.rotate(angulo); // a cauda fica do lado contrário ao planeta
        double tamanho = (double) getRaio() / RAIO_PEQUENO;
        pincel.scale(tamanho, tamanho); // aumenta o desenho do meteoro grande

        // Cauda de fogo
        int[] fogoX = {8, 45, 36, 66, 56, 92, 8};
        int[] fogoY = {-17, -14, -6, -6, 3, 8, 17};
        pincel.setColor(new Color(237, 28, 36));
        pincel.fillPolygon(fogoX, fogoY, fogoX.length);

        // Pedra (hexágono)
        int[] pedraX = {22, 11, -11, -22, -11, 11};
        int[] pedraY = {0, 19, 19, 0, -19, -19};
        pincel.setColor(new Color(78, 48, 34));
        pincel.fillPolygon(pedraX, pedraY, pedraX.length);

        pincel.dispose();
    }
}
