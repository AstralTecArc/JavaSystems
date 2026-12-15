import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// Guarda as 5 melhores pontuações em um arquivo no computador
public class Placar {

    public record Registro(int pontos, String data) { }

    private final Path arquivo;
    private final ArrayList<Registro> registros = new ArrayList<>();

    public Placar(Path arquivo) {
        this.arquivo = arquivo;
        try {
            if (Files.exists(arquivo)) {
                for (String linha : Files.readAllLines(arquivo)) {
                    String[] partes = linha.split(";");
                    registros.add(new Registro(Integer.parseInt(partes[0]), partes[1]));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Não consegui ler o placar: " + e.getMessage());
        }
    }

    public ArrayList<Registro> getRegistros() {
        return registros;
    }

    public void salvar(int pontos) {
        if (pontos <= 0) {
            return;
        }
        String hoje = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        registros.add(new Registro(pontos, hoje));
        registros.sort((a, b) -> b.pontos() - a.pontos()); // maior primeiro
        while (registros.size() > 5) {
            registros.remove(registros.size() - 1);
        }

        ArrayList<String> linhas = new ArrayList<>();
        for (Registro r : registros) {
            linhas.add(r.pontos() + ";" + r.data());
        }
        try {
            Files.write(arquivo, linhas);
        } catch (IOException e) {
            System.out.println("Não consegui salvar o placar: " + e.getMessage());
        }
    }
}
