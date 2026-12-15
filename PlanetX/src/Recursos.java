import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

// Carrega a fonte e a imagem do menu, que ficam junto do código
public class Recursos {

    private static final Font FONTE = carregarFonte();
    public static final BufferedImage MENU = carregarMenu();

    public static Font fonte(float tamanho) {
        return FONTE.deriveFont(tamanho);
    }

    private static InputStream abrir(String nome) throws IOException {
        InputStream entrada = Recursos.class.getResourceAsStream("/" + nome);
        return entrada != null ? entrada : new FileInputStream("src/" + nome);
    }

    private static Font carregarFonte() {
        try (InputStream entrada = abrir("fonte.ttf")) {
            return Font.createFont(Font.TRUETYPE_FONT, entrada);
        } catch (Exception e) {
            System.out.println("Não achei a fonte.ttf: " + e.getMessage());
            return new Font("SansSerif", Font.BOLD, 12);
        }
    }

    private static BufferedImage carregarMenu() {
        try (InputStream entrada = abrir("menu.png")) {
            return ImageIO.read(entrada);
        } catch (IOException e) {
            System.out.println("Não achei o menu.png: " + e.getMessage());
            return null;
        }
    }
}
