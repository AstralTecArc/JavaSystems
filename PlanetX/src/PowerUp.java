import java.awt.Color;
import java.awt.Graphics2D;

public class PowerUp {

    public enum Tipo { TIRO_RAPIDO, TIRO_MULTIPLO, TELEGUIADO, VELOCIDADE }

    private final Tipo tipo;
    private double angulo;       // posição na superfície do planeta
    private int tempo = 20 * 62; // some depois de uns 20 segundos

    public PowerUp(Tipo tipo, double angulo) {
        this.tipo = tipo;
        this.angulo = angulo;
    }

    // Gira junto com o planeta e gasta o tempo
    public void atualizar(double giroPlaneta) {
        angulo += giroPlaneta;
        tempo--;
    }

    public boolean sumiu() {
        return tempo <= 0;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public double getAngulo() {
        return angulo;
    }

    public void desenhar(Graphics2D g2, double x, double y) {
        // Nos últimos 3 segundos ele pisca, avisando que vai sumir
        if (tempo < 3 * 62 && (tempo / 8) % 2 == 0) {
            return;
        }

        Graphics2D pincel = (Graphics2D) g2.create();
        pincel.translate(x, y);
        Color cor = getCor();

        // Brilho: círculos transparentes que crescem e diminuem
        int pulso = (int) (4 * Math.sin(tempo * 0.1));
        pincel.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 55));
        for (int raio = 24; raio >= 14; raio -= 5) {
            int r = raio + pulso;
            pincel.fillOval(-r, -r, r * 2, r * 2);
        }

        pincel.setColor(cor);
        switch (tipo) {
            case TIRO_RAPIDO -> pincel.fillPolygon(
                    new int[] {0, 11, 0, -11}, new int[] {-12, 0, 12, 0}, 4);
            case TIRO_MULTIPLO -> pincel.fillPolygon(
                    new int[] {0, 12, 8, -8, -12}, new int[] {-12, -3, 10, 10, -3}, 5);
            case TELEGUIADO -> pincel.fillPolygon(
                    new int[] {0, 3, 13, 3, 0, -3, -13, -3},
                    new int[] {-13, -3, 0, 3, 13, 3, 0, -3}, 8);
            case VELOCIDADE -> {
                pincel.fillOval(-11, -11, 22, 22);
                pincel.setColor(new Color(160, 255, 250));
                pincel.fillOval(-7, -7, 14, 14);
            }
        }
        pincel.dispose();
    }

    public Color getCor() {
        return switch (tipo) {
            case TIRO_RAPIDO -> new Color(237, 28, 36);
            case TIRO_MULTIPLO -> new Color(255, 242, 0);
            case TELEGUIADO -> new Color(60, 90, 255);
            case VELOCIDADE -> new Color(0, 255, 240);
        };
    }
}
