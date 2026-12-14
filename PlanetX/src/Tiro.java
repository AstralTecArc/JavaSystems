import java.awt.Color;
import java.awt.Graphics2D;

public class Tiro {

    private static final double VELOCIDADE = 7;

    // Cada tiro tem a sua posição e a sua direção
    private double x;
    private double y;
    private final double angulo;

    public Tiro(double x, double y, double angulo) {
        this.x = x;
        this.y = y;
        this.angulo = angulo;
    }

    // Anda um pouco na direção em que foi disparado
    public void mover() {
        x += Math.cos(angulo) * VELOCIDADE;
        y += Math.sin(angulo) * VELOCIDADE;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean saiuDaTela(int largura, int altura) {
        return x < 0 || x > largura || y < 0 || y > altura;
    }

    public void desenhar(Graphics2D g2) {
        Graphics2D pincel = (Graphics2D) g2.create();
        pincel.translate(x, y);
        pincel.rotate(angulo + Math.PI / 2);

        int[] pontosX = {0, 5, -5};
        int[] pontosY = {-7, 5, 5};
        pincel.setColor(new Color(255, 242, 0));
        pincel.fillPolygon(pontosX, pontosY, 3);

        pincel.dispose();
    }
}
