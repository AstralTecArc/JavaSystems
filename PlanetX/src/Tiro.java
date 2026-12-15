import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class Tiro {

    private static final double VELOCIDADE = 9;

    // Cada tiro tem a sua posição e a sua direção
    private double x;
    private double y;
    private double angulo;
    private final boolean teleguiado;
    private int vida = 90; // o teleguiado some depois de uns 1,5 segundo

    public Tiro(double x, double y, double angulo, boolean teleguiado) {
        this.teleguiado = teleguiado;
        this.x = x;
        this.y = y;
        this.angulo = angulo;
    }

    // Anda um pouco na direção em que foi disparado
    public void mover() {
        vida--;
        x += Math.cos(angulo) * VELOCIDADE;
        y += Math.sin(angulo) * VELOCIDADE;
    }

    // Tiro teleguiado: vira aos poucos na direção do meteoro mais perto
    public void perseguir(ArrayList<Meteoro> meteoros, int centroX, int centroY) {
        if (!teleguiado) {
            return;
        }
        double menor = Double.MAX_VALUE;
        double desejado = angulo;
        for (Meteoro m : meteoros) {
            double mx = m.getX(centroX);
            double my = m.getY(centroY);
            boolean naTela = mx > 0 && mx < centroX * 2 && my > 0 && my < centroY * 2;
            double distancia = Math.hypot(mx - x, my - y);
            if (naTela && distancia < menor) {
                menor = distancia;
                desejado = Math.atan2(my - y, mx - x);
            }
        }
        double diferenca = Math.atan2(Math.sin(desejado - angulo), Math.cos(desejado - angulo));
        angulo += Math.max(-0.18, Math.min(0.18, diferenca));
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean saiuDaTela(int largura, int altura) {
        return (teleguiado && vida <= 0) || x < 0 || x > largura || y < 0 || y > altura;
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
