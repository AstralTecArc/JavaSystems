import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class PainelJogo extends JPanel {

    // Tela
    private static final int LARGURA = 900;
    private static final int ALTURA = 600;

    // Planeta (fica no centro)
    private static final int CENTRO_X = LARGURA / 2;
    private static final int CENTRO_Y = ALTURA / 2;
    private static final int RAIO_PLANETA = 100;
    private static final double GIRO_PLANETA = 0.005;
    private double anguloPlaneta = 0;

    // Power-ups
    private static final int DURACAO_PODER = 15 * 62; // uns 15 segundos
    private final ArrayList<PowerUp> powerUps = new ArrayList<>();
    private int tempoRapido = 0;
    private int tempoMultiplo = 0;
    private int tempoTeleguiado = 0;
    private int nivelVelocidade = 0; // de 0 a 3, dura até o fim do jogo
    private int tempo = 0;           // usado nas animações do fundo

    // Nave (os ângulos são em radianos; -PI/2 é o topo)
    private static final double VELOCIDADE_NAVE = 0.045;
    private double anguloNave = -Math.PI / 2;
    private boolean esquerda = false;
    private boolean direita = false;

    // Tiros
    private static final int ESPERA_ENTRE_TIROS = 12; // em quadros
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
    private Explosao explosao; // só existe quando o planeta explode

    private final Random sorteio = new Random();

    // Telas do jogo
    private enum Tela { MENU, PLACAR, JOGO }
    private Tela tela = Tela.MENU;
    private int opcao = 0; // botão marcado no menu
    private boolean pausado = false;
    private final Placar placar = new Placar(
            Path.of(System.getProperty("user.home"), ".defensor_do_planeta.txt"));

    // Estrelas: x, y e o momento do piscar
    private final int[][] estrelas = new int[80][3];

    public PainelJogo() {
        setPreferredSize(new Dimension(LARGURA, ALTURA));
        setBackground(Color.BLACK);
        setFocusable(true);

        for (int[] estrela : estrelas) {
            estrela[0] = sorteio.nextInt(LARGURA);
            estrela[1] = sorteio.nextInt(ALTURA);
            estrela[2] = sorteio.nextInt(628);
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

        // Mouse: passar por cima marca o botão, clicar escolhe
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                apontar(e);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (tela == Tela.MENU && apontar(e)) {
                    escolher();
                } else if (tela == Tela.PLACAR) {
                    tela = Tela.MENU;
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);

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
        if (!apertada) {
            return;
        }

        if (tela == Tela.MENU) {
            switch (tecla) {
                case KeyEvent.VK_UP -> opcao = (opcao + 2) % 3;
                case KeyEvent.VK_DOWN -> opcao = (opcao + 1) % 3;
                case KeyEvent.VK_ENTER -> escolher();
                default -> { }
            }
        } else if (tecla == KeyEvent.VK_ESCAPE) {
            if (tela == Tela.JOGO && !fimDeJogo) {
                placar.salvar(pontos); // saiu no meio: salva mesmo assim
            }
            tela = Tela.MENU;
        } else if (tecla == KeyEvent.VK_P && tela == Tela.JOGO) {
            pausado = !pausado;
        } else if (tecla == KeyEvent.VK_ENTER && fimDeJogo && explosaoTerminou()) {
            reiniciar();
        }
    }

    private boolean apontar(MouseEvent e) {
        for (int i = 0; i < Menu.OPCOES.length; i++) {
            if (Menu.botao(i).contains(e.getPoint())) {
                opcao = i;
                return true;
            }
        }
        return false;
    }

    private void escolher() {
        switch (opcao) {
            case 0 -> {
                reiniciar();
                tela = Tela.JOGO;
            }
            case 1 -> tela = Tela.PLACAR;
            default -> System.exit(0);
        }
    }

    // Muda os valores do jogo
    private void atualizar() {
        tempo++; // o fundo continua animado mesmo no fim de jogo
        if (explosao != null && tela == Tela.JOGO && !pausado) {
            explosao.atualizar();
        }
        if (tela != Tela.JOGO || pausado || fimDeJogo) {
            return; // o jogo fica parado
        }

        anguloPlaneta += GIRO_PLANETA;
        tempoRapido = Math.max(0, tempoRapido - 1);
        tempoMultiplo = Math.max(0, tempoMultiplo - 1);
        tempoTeleguiado = Math.max(0, tempoTeleguiado - 1);
        if (invencivel > 0) {
            invencivel--;
        }

        // Cada orbe de velocidade deixa a nave 25% mais rápida
        double velocidade = VELOCIDADE_NAVE * (1 + 0.25 * nivelVelocidade);
        if (esquerda) {
            anguloNave -= velocidade;
        }
        if (direita) {
            anguloNave += velocidade;
        }

        // Cria um tiro se o espaço está apertado e a espera acabou
        if (esperaTiro > 0) {
            esperaTiro--;
        }
        if (atirando && esperaTiro == 0) {
            atirar();
            esperaTiro = tempoRapido > 0 ? ESPERA_ENTRE_TIROS / 2 : ESPERA_ENTRE_TIROS;
        }

        // Move os tiros e apaga os que saíram da tela
        for (Tiro tiro : tiros) {
            tiro.perseguir(meteoros, CENTRO_X, CENTRO_Y);
            tiro.mover();
        }
        tiros.removeIf(tiro -> tiro.saiuDaTela(LARGURA, ALTURA));

        atualizarMeteoros();
        atualizarPowerUps();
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
            placar.salvar(pontos);
            if (vidaPlaneta == 0) {
                explosao = new Explosao(CENTRO_X, CENTRO_Y);
            }
        }
    }

    // O texto e o Enter só aparecem depois que a explosão passa
    private boolean explosaoTerminou() {
        return explosao == null || explosao.getIdade() > 70;
    }

    // Dá os pontos e, se o meteoro era grande, divide em dois
    private void destruir(Meteoro meteoro) {
        if (meteoro.isGrande()) {
            pontos += 200;
            double distancia = meteoro.getDistancia();
            // Os dois pedaços levam um empurrão para os lados e para trás
            for (int lado = -1; lado <= 1; lado += 2) {
                Meteoro pedaco = new Meteoro(meteoro.getAngulo() + 0.05 * lado, distancia, false);
                pedaco.empurrar(0.03 * lado, 4);
                meteoros.add(pedaco);
            }
            soltarPowerUp(meteoro);
        } else {
            pontos += 100;
        }
    }

    // Sorteia um tipo e solta de onde o meteoro grande foi destruído
    private void soltarPowerUp(Meteoro meteoro) {
        PowerUp.Tipo[] tipos = PowerUp.Tipo.values();
        PowerUp.Tipo tipo = tipos[sorteio.nextInt(tipos.length)];
        powerUps.add(new PowerUp(tipo, meteoro.getAngulo(), meteoro.getDistancia()));
    }

    private void atualizarPowerUps() {
        for (int i = powerUps.size() - 1; i >= 0; i--) {
            PowerUp poder = powerUps.get(i);
            poder.atualizar(GIRO_PLANETA, RAIO_PLANETA + 14);

            double distancia = Math.hypot(getPoderX(poder) - getNaveX(), getPoderY(poder) - getNaveY());
            if (distancia < 24) { // a nave pegou
                switch (poder.getTipo()) {
                    case TIRO_RAPIDO -> tempoRapido = DURACAO_PODER;
                    case TIRO_MULTIPLO -> tempoMultiplo = DURACAO_PODER;
                    case TELEGUIADO -> tempoTeleguiado = DURACAO_PODER;
                    case VELOCIDADE -> nivelVelocidade = Math.min(3, nivelVelocidade + 1);
                }
                powerUps.remove(i);
            } else if (poder.sumiu()) {
                powerUps.remove(i);
            }
        }
    }

    private double getPoderX(PowerUp poder) {
        return CENTRO_X + Math.cos(poder.getAngulo()) * poder.getDistancia();
    }

    private double getPoderY(PowerUp poder) {
        return CENTRO_Y + Math.sin(poder.getAngulo()) * poder.getDistancia();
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
        powerUps.clear();
        tempoRapido = 0;
        tempoMultiplo = 0;
        tempoTeleguiado = 0;
        nivelVelocidade = 0;
        vidaPlaneta = VIDA_MAXIMA;
        anguloNave = -Math.PI / 2;
        esperaTiro = 0;
        esperaMeteoro = 60;
        vidas = VIDAS_INICIAIS;
        invencivel = 0;
        pontos = 0;
        fimDeJogo = false;
        pausado = false;
        explosao = null;
    }

    private void atirar() {
        // O tiro nasce na frente do bico da nave
        double distancia = RAIO_PLANETA + 36;
        double x = CENTRO_X + Math.cos(anguloNave) * distancia;
        double y = CENTRO_Y + Math.sin(anguloNave) * distancia;
        boolean teleguiado = tempoTeleguiado > 0;
        tiros.add(new Tiro(x, y, anguloNave, teleguiado));
        if (tempoMultiplo > 0) {
            tiros.add(new Tiro(x, y, anguloNave - 0.2, teleguiado));
            tiros.add(new Tiro(x, y, anguloNave + 0.2, teleguiado));
        }
    }

    // Desenha tudo na tela
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (tela == Tela.MENU) {
            Menu.desenhar(g2, opcao);
            g2.dispose();
            return;
        }
        if (tela == Tela.PLACAR) {
            Menu.desenharPlacar(g2, placar);
            g2.dispose();
            return;
        }

        if (explosao != null) {
            explosao.tremer(g2);
        }
        desenharFundo(g2);
        if (fimDeJogo) {
            desenharFimDeJogo(g2);
        } else {
            desenharPlaneta(g2);
            for (PowerUp poder : powerUps) {
                poder.desenhar(g2, getPoderX(poder), getPoderY(poder));
            }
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
        if (pausado) {
            Menu.texto(g2, "PAUSADO - aperte P", CENTRO_X, 90, 28, Color.WHITE);
        }

        g2.dispose();
    }

    private void desenharFundo(Graphics2D g2) {
        for (int[] estrela : estrelas) {
            // A transparência sobe e desce devagar: a estrela pisca
            int brilho = (int) (150 + 105 * Math.sin(tempo * 0.02 + estrela[2] / 100.0));
            g2.setColor(new Color(255, 255, 255, brilho));
            g2.fillOval(estrela[0], estrela[1], 3, 3);
        }

        // Sol no canto (só cenário)
        int pulso = (int) (8 * Math.sin(tempo * 0.03)); // o sol pulsa
        desenharCirculo(g2, LARGURA, 0, 190 + pulso, new Color(204, 82, 0));
        desenharCirculo(g2, LARGURA, 0, 165 + pulso, new Color(255, 127, 39));
        desenharCirculo(g2, LARGURA, 0, 130 + pulso / 2, new Color(255, 242, 0));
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
        g2.setFont(Recursos.fonte(14));
        desenharTextoCentralizado(g2, vidaPlaneta + "/" + VIDA_MAXIMA, y + 16);
    }

    private void desenharVidasEPontos(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(Recursos.fonte(20));
        g2.drawString("Pontos: " + pontos, 20, 35);

        for (int i = 0; i < vidas; i++) { // um triângulo para cada vida
            desenharNave(g2, LARGURA - 130 + i * 40, ALTURA - 28, 0);
        }
        if (fimDeJogo) {
            return; // no fim de jogo não mostra os poderes
        }

        // Poderes ativos, com os segundos que faltam
        g2.setFont(Recursos.fonte(14));
        int linha = 60;
        linha = escreverPoder(g2, "Tiro rápido", tempoRapido, new Color(255, 90, 90), linha);
        linha = escreverPoder(g2, "Tiro triplo", tempoMultiplo, new Color(255, 242, 0), linha);
        linha = escreverPoder(g2, "Teleguiado", tempoTeleguiado, new Color(120, 150, 255), linha);
        if (nivelVelocidade > 0) {
            g2.setColor(new Color(0, 255, 240));
            g2.drawString("Velocidade nível " + nivelVelocidade, 20, linha);
        }
    }

    private int escreverPoder(Graphics2D g2, String nome, int restante, Color cor, int linha) {
        if (restante == 0) {
            return linha;
        }
        g2.setColor(cor);
        g2.drawString(nome + " " + (restante / 62 + 1) + "s", 20, linha);
        return linha + 20;
    }

    private void desenharFimDeJogo(Graphics2D g2) {
        String titulo;
        if (vidaPlaneta == 0) {
            explosao.desenhar(g2); // explosão no lugar do planeta
            titulo = "O PLANETA EXPLODIU!";
        } else {
            desenharPlaneta(g2);
            titulo = "SUA NAVE FOI DESTRUÍDA!";
        }

        if (!explosaoTerminou()) {
            return; // primeiro só a explosão
        }
        g2.setColor(Color.WHITE);
        g2.setFont(Recursos.fonte(32));
        desenharTextoCentralizado(g2, titulo, CENTRO_Y - 180);
        g2.setFont(Recursos.fonte(20));
        desenharTextoCentralizado(g2, "Você fez " + pontos + " pontos", CENTRO_Y + 180);
        desenharTextoCentralizado(g2, "Enter: jogar de novo   Esc: menu", CENTRO_Y + 215);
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
