import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class PainelJogo extends JPanel {

    // Tela
    private static final int LARGURA = 900;
    private static final int ALTURA = 700;

    // Planeta (fica no centro)
    private static final int CENTRO_X = LARGURA / 2;
    private static final int CENTRO_Y = ALTURA / 2;
    private static final int RAIO_PLANETA = 100;
    private double anguloPlaneta = 0;

    // Nave (os ângulos são em radianos; -PI/2 é o topo)
    private static final double VELOCIDADE_NAVE = 0.05;
    private double anguloNave = -Math.PI / 2;
    private boolean esquerda = false;
    private boolean direita = false;

    // Tiros
    private static final int ESPERA_ENTRE_TIROS = 15; // em quadros
    private final ArrayList<Tiro> tiros = new ArrayList<>();
    private boolean atirando = false;
    private int esperaTiro = 0;

    // Vidas e pontos
    private static final int VIDAS_INICIAIS = 3;
    private static final int TEMPO_PISCANDO = 120; // em quadros (uns 2 segundos)
    private int vidas = VIDAS_INICIAIS;
    private int invencivel = 0; // quadros que faltam para parar de piscar
    private int pontos = 0;

    // Meteoros
    private static final int ESPERA_INICIAL = 90; // em quadros
    private static final int ESPERA_MINIMA = 35;
    private final ArrayList<Meteoro> meteoros = new ArrayList<>();
    private int esperaMeteoro = 60;

    // Vida do planeta
    private static final int VIDA_MAXIMA = 15000;
    private static final int DANO_PEQUENO = 1000;
    private static final int DANO_GRANDE = 2000;
    private int vidaPlaneta = VIDA_MAXIMA;
    private boolean fimDeJogo = false;

    private final Random sorteio = new Random();

    // Estrelas: cada uma tem um x e um y
    private final int[][] estrelas = new int[80][2];

    public PainelJogo() {
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setBackground(Color.BLACK);
        setFocusable(true);

        for (int i = 0; i < estrelas.length; i++) {
            estrelas[i][0] = sorteio.nextInt(LARGURA);
            estrelas[i][1] = sorteio.nextInt(ALTURA);
        }

        // Teclado: guarda se a tecla está apertada ou não
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                mudarTecla(e.getKeyCode(), true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                mudarTecla(e.getKeyCode(), false);
            }
        });

        // Laço do jogo: roda mais ou menos 60 vezes por segundo
        new Timer(16, e -> {
            atualizar();
            repaint();
        }).start();
    }

    private void mudarTecla(int tecla, boolean apertada) {
        if (tecla == KeyEvent.VK_LEFT) {
            esquerda = apertada;
        }
        if (tecla == KeyEvent.VK_RIGHT) {
            direita = apertada;
        }
        if (tecla == KeyEvent.VK_SPACE) {
            atirando = apertada;
        }
        if (tecla == KeyEvent.VK_ENTER && apertada && fimDeJogo) {
            reiniciar();
        }
    }

    // Muda os valores do jogo
    private void atualizar() {
        if (fimDeJogo) {
            return; // o jogo fica parado até apertar Enter
        }

        anguloPlaneta += 0.005;
        if (invencivel > 0) {
            invencivel--;
        }

        if (esquerda) {
            anguloNave -= VELOCIDADE_NAVE;
        }
        if (direita) {
            anguloNave += VELOCIDADE_NAVE;
        }

        // Cria um tiro se o espaço está apertado e a espera acabou
        if (esperaTiro > 0) {
            esperaTiro--;
        }
        if (atirando && esperaTiro == 0) {
            atirar();
            esperaTiro = ESPERA_ENTRE_TIROS;
        }

        // Move os tiros e apaga os que saíram da tela
        for (Tiro tiro : tiros) {
            tiro.mover();
        }
        tiros.removeIf(tiro -> tiro.saiuDaTela(LARGURA, ALTURA));

        atualizarMeteoros();
    }

    private void atualizarMeteoros() {
        // Cria um meteoro novo de tempos em tempos, vindo de um lado sorteado
        esperaMeteoro--;
        if (esperaMeteoro <= 0) {
            double lado = sorteio.nextDouble() * Math.PI * 2;
            boolean grande = sorteio.nextInt(4) == 0; // 1 em cada 4 é grande
            meteoros.add(new Meteoro(lado, 600, grande));

            // Quanto mais pontos, menor a espera (vêm mais meteoros)
            esperaMeteoro = Math.max(ESPERA_MINIMA, ESPERA_INICIAL - pontos / 500 * 5);
        }

        // Percorre de trás para frente, porque vamos tirar itens da lista
        for (int i = meteoros.size() - 1; i >= 0; i--) {
            Meteoro meteoro = meteoros.get(i);
            meteoro.mover();

            if (acertouTiro(meteoro)) {
                meteoros.remove(i);
                destruir(meteoro);
            } else if (invencivel == 0 && acertouNave(meteoro)) {
                meteoros.remove(i);
                vidas--;
                invencivel = TEMPO_PISCANDO;
            } else if (meteoro.getDistancia() <= RAIO_PLANETA + meteoro.getRaio()) {
                meteoros.remove(i); // bateu no planeta
                vidaPlaneta -= meteoro.isGrande() ? DANO_GRANDE : DANO_PEQUENO;
            }
        }

        if (vidaPlaneta <= 0 || vidas <= 0) {
            vidaPlaneta = Math.max(vidaPlaneta, 0);
            fimDeJogo = true;
        }
    }

    // Dá os pontos e, se o meteoro era grande, divide em dois
    private void destruir(Meteoro meteoro) {
        if (meteoro.isGrande()) {
            pontos += 200;
            double distancia = meteoro.getDistancia();
            meteoros.add(new Meteoro(meteoro.getAngulo() - 0.25, distancia, false));
            meteoros.add(new Meteoro(meteoro.getAngulo() + 0.25, distancia, false));
        } else {
            pontos += 100;
        }
    }

    private boolean acertouNave(Meteoro meteoro) {
        double distancia = Math.hypot(meteoro.getX(CENTRO_X) - getNaveX(),
                meteoro.getY(CENTRO_Y) - getNaveY());
        return distancia < meteoro.getRaio() + 12;
    }

    private double getNaveX() {
        return CENTRO_X + Math.cos(anguloNave) * (RAIO_PLANETA + 14);
    }

    private double getNaveY() {
        return CENTRO_Y + Math.sin(anguloNave) * (RAIO_PLANETA + 14);
    }

    // Se um tiro encostou no meteoro, apaga o tiro e devolve true
    private boolean acertouTiro(Meteoro meteoro) {
        double meteoroX = meteoro.getX(CENTRO_X);
        double meteoroY = meteoro.getY(CENTRO_Y);

        for (int i = 0; i < tiros.size(); i++) {
            Tiro tiro = tiros.get(i);
            double distancia = Math.hypot(tiro.getX() - meteoroX, tiro.getY() - meteoroY);
            if (distancia < meteoro.getRaio() + 5) {
                tiros.remove(i);
                return true;
            }
        }
        return false;
    }

    private void reiniciar() {
        tiros.clear();
        meteoros.clear();
        vidaPlaneta = VIDA_MAXIMA;
        anguloNave = -Math.PI / 2;
        esperaTiro = 0;
        esperaMeteoro = 60;
        vidas = VIDAS_INICIAIS;
        invencivel = 0;
        pontos = 0;
        fimDeJogo = false;
    }

    private void atirar() {
        // O tiro nasce na frente do bico da nave
        double distancia = RAIO_PLANETA + 36;
        double x = CENTRO_X + Math.cos(anguloNave) * distancia;
        double y = CENTRO_Y + Math.sin(anguloNave) * distancia;
        tiros.add(new Tiro(x, y, anguloNave));
    }

    // Desenha tudo na tela
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        desenharFundo(g2);
        if (fimDeJogo) {
            desenharFimDeJogo(g2);
        } else {
            desenharPlaneta(g2);
            for (Tiro tiro : tiros) {
                tiro.desenhar(g2);
            }
            // Enquanto está invencível, a nave some e aparece (pisca)
            if ((invencivel / 8) % 2 == 0) {
                desenharNave(g2, getNaveX(), getNaveY(), anguloNave + Math.PI / 2);
            }
            for (Meteoro meteoro : meteoros) {
                meteoro.desenhar(g2, CENTRO_X, CENTRO_Y);
            }
        }
        desenharBarraVida(g2);
        desenharVidasEPontos(g2);

        g2.dispose();
    }

    private void desenharFundo(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        for (int[] estrela : estrelas) {
            g2.fillOval(estrela[0], estrela[1], 3, 3);
        }

        // Sol no canto (só cenário)
        desenharCirculo(g2, LARGURA, 0, 190, new Color(204, 82, 0));
        desenharCirculo(g2, LARGURA, 0, 165, new Color(255, 127, 39));
        desenharCirculo(g2, LARGURA, 0, 130, new Color(255, 242, 0));
    }

    private void desenharPlaneta(Graphics2D g2) {
        // Cópia do "pincel", para girar só o planeta
        Graphics2D giro = (Graphics2D) g2.create();
        giro.rotate(anguloPlaneta, CENTRO_X, CENTRO_Y);

        Color escuro = new Color(163, 13, 22);
        desenharCirculo(giro, CENTRO_X, CENTRO_Y, RAIO_PLANETA, escuro);
        desenharCirculo(giro, CENTRO_X, CENTRO_Y, RAIO_PLANETA - 6, new Color(237, 28, 36));

        // Crateras
        desenharCirculo(giro, CENTRO_X + 32, CENTRO_Y - 45, 25, escuro);
        desenharCirculo(giro, CENTRO_X - 60, CENTRO_Y - 42, 7, escuro);
        desenharCirculo(giro, CENTRO_X, CENTRO_Y, 14, escuro);
        desenharCirculo(giro, CENTRO_X - 53, CENTRO_Y + 30, 15, escuro);
        desenharCirculo(giro, CENTRO_X + 50, CENTRO_Y + 40, 15, escuro);
        desenharCirculo(giro, CENTRO_X + 8, CENTRO_Y + 75, 14, escuro);

        giro.dispose();
    }

    // Usado para a nave e também para os ícones das vidas
    private void desenharNave(Graphics2D g2, double x, double y, double giro) {
        Graphics2D nave = (Graphics2D) g2.create();
        nave.translate(x, y);
        nave.rotate(giro); // bico apontando para fora

        int[] pontosX = {0, 13, -13};
        int[] pontosY = {-18, 12, 12};
        nave.setColor(new Color(255, 242, 0));
        nave.fillPolygon(pontosX, pontosY, 3);
        nave.setColor(new Color(185, 180, 0)); // contorno, como no desenho
        nave.setStroke(new BasicStroke(3));
        nave.drawPolygon(pontosX, pontosY, 3);

        nave.dispose();
    }

    private void desenharBarraVida(Graphics2D g2) {
        int largura = 450;
        int x = CENTRO_X - largura / 2;
        int y = ALTURA - 40;

        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(x, y, largura, 22);
        g2.setColor(new Color(255, 242, 0));
        g2.fillRect(x, y, largura * vidaPlaneta / VIDA_MAXIMA, 22);

        g2.setColor(Color.RED);
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        desenharTextoCentralizado(g2, vidaPlaneta + "/" + VIDA_MAXIMA, y + 16);
    }

    private void desenharVidasEPontos(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.drawString("Pontos: " + pontos, 20, 35);

        // Um triângulo para cada vida
        for (int i = 0; i < vidas; i++) {
            desenharNave(g2, LARGURA - 130 + i * 40, ALTURA - 28, 0);
        }
    }

    private void desenharFimDeJogo(Graphics2D g2) {
        String titulo;
        if (vidaPlaneta == 0) {
            // Explosão no lugar do planeta
            desenharCirculo(g2, CENTRO_X, CENTRO_Y, 150, new Color(204, 82, 0));
            desenharCirculo(g2, CENTRO_X, CENTRO_Y, 110, new Color(255, 127, 39));
            desenharCirculo(g2, CENTRO_X, CENTRO_Y, 65, new Color(255, 242, 0));
            titulo = "O PLANETA EXPLODIU!";
        } else {
            desenharPlaneta(g2);
            titulo = "SUA NAVE FOI DESTRUÍDA!";
        }

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 32));
        desenharTextoCentralizado(g2, titulo, CENTRO_Y - 180);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        desenharTextoCentralizado(g2, "Você fez " + pontos + " pontos", CENTRO_Y + 180);
        desenharTextoCentralizado(g2, "Aperte Enter para jogar de novo", CENTRO_Y + 215);
    }

    private void desenharTextoCentralizado(Graphics2D g2, String texto, int y) {
        int larguraTexto = g2.getFontMetrics().stringWidth(texto);
        g2.drawString(texto, CENTRO_X - larguraTexto / 2, y);
    }

    private void desenharCirculo(Graphics2D g2, int x, int y, int raio, Color cor) {
        g2.setColor(cor);
        g2.fillOval(x - raio, y - raio, raio * 2, raio * 2);
    }
}
