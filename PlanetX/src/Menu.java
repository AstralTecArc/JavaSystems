import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

// Desenha o menu inicial e a tela do placar
public class Menu {

    public static final String[] OPCOES = {"JOGAR", "PLACAR", "SAIR"};

    public static Rectangle botao(int i) {
        return new Rectangle(510, 255 + i * 65, 220, 50);
    }

    public static void desenhar(Graphics2D g2, int escolhida) {
        g2.drawImage(Recursos.MENU, 0, 0, 900, 600, null);
        texto(g2, "DEFENSOR", 460, 80, 52, Color.WHITE);
        texto(g2, "DO PLANETA", 460, 135, 44, new Color(255, 204, 0));

        for (int i = 0; i < OPCOES.length; i++) {
            Rectangle r = botao(i);
            boolean marcada = i == escolhida;
            g2.setColor(marcada ? new Color(255, 204, 0) : new Color(0, 0, 0, 180));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 16, 16);
            g2.setColor(new Color(255, 204, 0));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 16, 16);
            texto(g2, OPCOES[i], (int) r.getCenterX(), r.y + 34, 24, marcada ? Color.BLACK : Color.WHITE);
        }
        texto(g2, "Setas e Enter, ou clique", 505, 580, 14, Color.LIGHT_GRAY);
    }

    public static void desenharPlacar(Graphics2D g2, Placar placar) {
        g2.drawImage(Recursos.MENU, 0, 0, 900, 600, null);
        g2.setColor(new Color(0, 0, 0, 210));
        g2.fillRect(0, 0, 900, 600);
        texto(g2, "PLACAR", 450, 110, 48, new Color(255, 204, 0));

        if (placar.getRegistros().isEmpty()) {
            texto(g2, "Nenhuma partida salva ainda", 450, 260, 22, Color.WHITE);
        }
        int y = 210;
        int posicao = 1;
        for (Placar.Registro r : placar.getRegistros()) {
            texto(g2, posicao + "º", 260, y, 26, Color.WHITE);
            texto(g2, String.valueOf(r.pontos()), 430, y, 26, Color.WHITE);
            texto(g2, r.data(), 620, y, 20, Color.LIGHT_GRAY);
            y += 55;
            posicao++;
        }
        texto(g2, "Esc para voltar", 450, 540, 18, Color.LIGHT_GRAY);
    }

    // Escreve um texto centralizado no ponto x
    public static void texto(Graphics2D g2, String texto, int x, int y, int tamanho, Color cor) {
        g2.setFont(Recursos.fonte(tamanho));
        g2.setColor(cor);
        g2.drawString(texto, x - g2.getFontMetrics().stringWidth(texto) / 2, y);
    }
}
