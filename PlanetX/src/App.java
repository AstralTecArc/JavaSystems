import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Defensor do Planeta");
            PainelJogo painel = new PainelJogo();

            janela.add(painel);
            janela.setResizable(false);
            janela.pack(); // ajusta a janela ao tamanho do painel
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setLocationRelativeTo(null); // centraliza na tela
            janela.setVisible(true);

            painel.requestFocusInWindow(); // para o teclado funcionar
        });
    }
}
