import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Random;

// Explosão do planeta: bola de fogo, onda de choque, faíscas e pedaços voando
public class Explosao {

    private static class Particula {
        double angulo;
        double velocidade;
        double tamanho;
        double giro;
        Color cor;
        boolean pedaco; // pedaço do planeta (as outras são faíscas)
    }

    private final int centroX;
    private final int centroY;
    private final Random sorteio = new Random();
    private final ArrayList<Particula> particulas = new ArrayList<>();
    private int idade = 0;

    public Explosao(int centroX, int centroY) {
        this.centroX = centroX;
        this.centroY = centroY;

        Color[] fogo = {new Color(255, 242, 0), new Color(255, 160, 0), new Color(255, 90, 20)};
        for (int i = 0; i < 90; i++) {
            Particula p = nova(2 + sorteio.nextDouble() * 7, 4 + sorteio.nextDouble() * 8);
            p.cor = fogo[sorteio.nextInt(fogo.length)];
        }
        Color[] rocha = {new Color(237, 28, 36), new Color(163, 13, 22)};
        for (int i = 0; i < 16; i++) {
            Particula p = nova(1.5 + sorteio.nextDouble() * 3.5, 12 + sorteio.nextDouble() * 16);
            p.cor = rocha[sorteio.nextInt(rocha.length)];
            p.pedaco = true;
        }
    }

    private Particula nova(double velocidade, double tamanho) {
        Particula p = new Particula();
        p.angulo = sorteio.nextDouble() * Math.PI * 2;
        p.velocidade = velocidade;
        p.tamanho = tamanho;
        p.giro = (sorteio.nextDouble() - 0.5) * 0.2;
        particulas.add(p);
        return p;
    }

    public void atualizar() {
        idade++;
    }

    public int getIdade() {
        return idade;
    }

    // Faz a tela tremer no começo da explosão
    public void tremer(Graphics2D g2) {
        if (idade < 45) {
            double forca = 9 * (1 - idade / 45.0);
            g2.translate((sorteio.nextDouble() - 0.5) * forca * 2, (sorteio.nextDouble() - 0.5) * forca * 2);
        }
    }

    public void desenhar(Graphics2D g2) {
        desenharBolaDeFogo(g2);
        desenharOnda(g2);
        for (Particula p : particulas) {
            if (p.pedaco) {
                desenharPedaco(g2, p);
            } else {
                desenharFaisca(g2, p);
            }
        }
    }

    private void desenharBolaDeFogo(Graphics2D g2) {
        int transparencia = idade < 50 ? 255 : (int) Math.max(0, 255 - (idade - 50) * 4);
        if (transparencia == 0) {
            return;
        }
        int raio = (int) (150 * Math.min(1, idade / 25.0));
        int[] tamanhos = {raio, raio * 73 / 100, raio * 43 / 100};
        Color[] cores = {new Color(204, 82, 0), new Color(255, 127, 39), new Color(255, 242, 0)};
        for (int i = 0; i < 3; i++) {
            g2.setColor(new Color(cores[i].getRed(), cores[i].getGreen(), cores[i].getBlue(), transparencia));
            g2.fillOval(centroX - tamanhos[i], centroY - tamanhos[i], tamanhos[i] * 2, tamanhos[i] * 2);
        }
    }

    private void desenharOnda(Graphics2D g2) {
        if (idade >= 60) {
            return;
        }
        int raio = idade * 8;
        g2.setStroke(new BasicStroke(Math.max(1, 12 - idade / 5f)));
        g2.setColor(new Color(255, 255, 255, 220 - idade * 3));
        g2.drawOval(centroX - raio, centroY - raio, raio * 2, raio * 2);
        g2.setStroke(new BasicStroke(1));
    }

    // Distância percorrida: a velocidade diminui um pouco a cada quadro
    private double distancia(Particula p) {
        return p.velocidade * (1 - Math.pow(0.97, idade)) / 0.03;
    }

    private void desenharFaisca(Graphics2D g2, Particula p) {
        int transparencia = (int) Math.max(0, 255 - idade * 2.2);
        double tamanho = p.tamanho * Math.max(0, 1 - idade / 130.0);
        if (transparencia == 0 || tamanho < 1) {
            return;
        }
        double x = centroX + Math.cos(p.angulo) * distancia(p);
        double y = centroY + Math.sin(p.angulo) * distancia(p);
        g2.setColor(new Color(p.cor.getRed(), p.cor.getGreen(), p.cor.getBlue(), transparencia));
        g2.fillOval((int) (x - tamanho / 2), (int) (y - tamanho / 2), (int) tamanho, (int) tamanho);
    }

    private void desenharPedaco(Graphics2D g2, Particula p) {
        int transparencia = idade < 150 ? 255 : Math.max(0, 255 - (idade - 150) * 3);
        if (transparencia == 0) {
            return;
        }
        Graphics2D pincel = (Graphics2D) g2.create();
        pincel.translate(centroX + Math.cos(p.angulo) * distancia(p),
                centroY + Math.sin(p.angulo) * distancia(p));
        pincel.rotate(p.giro * idade);
        int t = (int) p.tamanho;
        pincel.setColor(new Color(p.cor.getRed(), p.cor.getGreen(), p.cor.getBlue(), transparencia));
        pincel.fillPolygon(new int[] {-t, t, t / 3}, new int[] {t / 2, 0, -t}, 3);
        pincel.dispose();
    }
}
