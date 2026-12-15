import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class Meteoro {

    private static final int RAIO_PEQUENO = 22;
    private static final int RAIO_GRANDE = 36;
    private static final double VELOCIDADE = 1.2;

    private double angulo;        // de que lado ele vem
    private double desvio = 0;    // recuo para o lado (quando se divide)
    private double recuo = 0;     // recuo para trás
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
        distancia += recuo - VELOCIDADE;
        angulo += desvio;
        recuo *= 0.92;  // o empurrão vai perdendo força
        desvio *= 0.92;
    }

    public void empurrar(double desvio, double recuo) {
        this.desvio = desvio;
        this.recuo = recuo;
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

        // Contorno vermelho em volta (só enfeite, não conta na colisão)
        pincel.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        pincel.setColor(new Color(255, 0, 0));
        pincel.drawPolyline(new int[] {105, -13, -29, -14, 95}, new int[] {-29, -29, 0, 29, 29}, 5);

        // Cauda de fogo
        int[] fogoX = {11, 94, 73, 56, 45, 11};
        int[] fogoY = {-19, -19, -1, -1, 19, 19};
        pincel.setColor(new Color(251, 204, 21));
        pincel.fillPolygon(fogoX, fogoY, fogoX.length);
        pincel.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        pincel.setColor(new Color(255, 101, 0));
        pincel.drawPolygon(fogoX, fogoY, fogoX.length);

        // Pedra (hexágono): é a parte que você precisa acertar
        int[] pedraX = {22, 11, -11, -22, -11, 11};
        int[] pedraY = {0, 19, 19, 0, -19, -19};
        pincel.setColor(new Color(176, 70, 0));
        pincel.fillPolygon(pedraX, pedraY, pedraX.length);
        pincel.setColor(new Color(255, 101, 0));
        pincel.drawPolygon(pedraX, pedraY, pedraX.length);

        // Três crateras
        pincel.fillOval(-11, -10, 6, 6);
        pincel.fillOval(4, -7, 6, 6);
        pincel.fillOval(-1, 4, 6, 6);

        pincel.dispose();
    }
}
