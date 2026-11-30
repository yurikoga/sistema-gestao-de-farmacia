import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoDB {
	private static final String URL = "jdbc:mysql://localhost:3306/farmacia_db?useTimezone=true&serverTimezone=UTC";
	private static final String USER = "root";
	private static final String PASS = "root"; // Ajustar caso o MySQL dos alunos tenha senha

	public static Connection getConexao() {
		try {
			return DriverManager.getConnection(URL, USER, PASS);
		} catch (SQLException e) {
			throw new RuntimeException("Erro na conexão com o Banco de Dados: " + e.getMessage());
		}
	}
}
