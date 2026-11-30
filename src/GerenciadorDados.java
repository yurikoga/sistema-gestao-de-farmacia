import java.util.prefs.Preferences;

public class GerenciadorDados {
	// Cria um espaço exclusivo para o seu projeto
	private static final Preferences prefs = Preferences.userNodeForPackage(GerenciadorDados.class);

	// Salvar a informação
	public static void salvarNome(String nome) {
		prefs.put("usuario_nome", nome);
	}

	// Recuperar a informação (retorna "Convidado" se não houver nada salvo ainda)
	public static String carregarNome() {
		return prefs.get("usuario_nome", "Convidado");
	}
}
