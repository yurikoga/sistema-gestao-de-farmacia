import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

	public boolean autenticar(String login, String senha) {
		String sql = "SELECT * FROM usuarios WHERE login = ? AND senha = ?";
		try (Connection conn = ConexaoDB.getConexao();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, login);
			stmt.setString(2, senha);
			ResultSet rs = stmt.executeQuery();

			return rs.next(); // Retorna true se encontrou o usuário

		} catch (SQLException e) {
			throw new RuntimeException("Erro ao autenticar: " + e.getMessage());
		}
	}

	public void inserir(Usuario usuario) {
		String sql = "INSERT INTO usuarios (login, senha) VALUES (?, ?)";
		try (Connection conn = ConexaoDB.getConexao();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, usuario.getLogin());
			stmt.setString(2, usuario.getSenha());
			stmt.execute();

		} catch (SQLException e) {
			throw new RuntimeException("Erro ao cadastrar usuário: " + e.getMessage());
		}
	}
}
