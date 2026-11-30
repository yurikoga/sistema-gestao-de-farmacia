import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RemedioDAO {

	// [BRAVO-01] Inserção parametrizada com os novos campos farmacêuticos
	// Por quê: Utiliza PreparedStatement para prevenir SQL Injection e converte tipos Java (LocalDate/BigDecimal) para SQL.
	public void inserir(Remedio remedio) {
		String sql = "INSERT INTO remedios (nome, principio_ativo, fabricante, dosagem, forma_farmaceutica, " +
				"qtd_embalagem, observacao, lote, data_validade, exige_receita, preco, quantidade_estoque, estoque_minimo) " +
				"VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (Connection conn = ConexaoDB.getConexao();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setString(1, remedio.getNome());
			stmt.setString(2, remedio.getPrincipioAtivo());
			stmt.setString(3, remedio.getFabricante());
			stmt.setString(4, remedio.getDosagem());
			stmt.setString(5, remedio.getFormaFarmaceutica());
			stmt.setInt(6, remedio.getQtdEmbalagem());
			stmt.setString(7, remedio.getObservacao());
			stmt.setString(8, remedio.getLote());
			stmt.setDate(9, Date.valueOf(remedio.getDataValidade()));
			stmt.setBoolean(10, remedio.isExigeReceita());
			stmt.setBigDecimal(11, remedio.getPreco());
			stmt.setInt(12, remedio.getQuantidadeEstoque());
			stmt.setInt(13, remedio.getEstoqueMinimo());

			stmt.execute();
		} catch (SQLException e) {
			throw new RuntimeException("Erro ao inserir medicamento: " + e.getMessage(), e);
		}
	}


	// [FOXTROT-01] Listagem padrão ordenada alfabeticamente pelo nome do medicamento
	// Por quê: Garante que, ao abrir a tela ou limpar a busca, os itens apareçam sempre organizados de A a Z.
	public List<Remedio> listarTodos() {
		return buscar("", "NOME");
	}

	// [FOXTROT-02] Busca dinâmica no MySQL com LIKE e ordenação alfabética
	// Por quê: Delega a filtragem ao banco de dados usando PreparedStatement (seguro contra SQL Injection),
	// buscando tanto pelo nome comercial quanto pelo princípio ativo em ordem alfabética.
	public List<Remedio> buscarPorNome(String termo) {
		return buscar(termo, "NOME");
	}

	// [FOXTROT-03] Baixa atômica de estoque no MySQL (Venda ou Doação)
	// Por quê: Subtrai diretamente no banco e exige que o saldo atual seja maior ou igual à saída,
	// impedindo estoque negativo e garantindo integridade mesmo em acessos simultâneos.
	public void registrarSaidaEstoque(int idRemedio, int qtdSaida) {
		if (qtdSaida <= 0) {
			throw new IllegalArgumentException("A quantidade de saída deve ser maior que zero.");
		}

		String sql = "UPDATE remedios SET quantidade_estoque = quantidade_estoque - ? " +
				"WHERE id = ? AND quantidade_estoque >= ?";

		try (Connection conn = ConexaoDB.getConexao();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {

			stmt.setInt(1, qtdSaida);
			stmt.setInt(2, idRemedio);
			stmt.setInt(3, qtdSaida);

			int linhasAfetadas = stmt.executeUpdate();
			if (linhasAfetadas == 0) {
				throw new RuntimeException("Estoque insuficiente ou medicamento não encontrado.");
			}

		} catch (SQLException e) {
			throw new RuntimeException("Erro ao registrar saída do estoque: " + e.getMessage(), e);
		}
	}

	public void atualizar(Remedio remedio) {
		String sql = "UPDATE remedios SET nome=?, principio_ativo=?, fabricante=?, dosagem=?, forma_farmaceutica=?, qtd_embalagem=?, observacao=?, lote=?, data_validade=?, exige_receita=?, preco=?, quantidade_estoque=?, estoque_minimo=? WHERE id=?";
		try (Connection conn = ConexaoDB.getConexao();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, remedio.getNome());
			stmt.setString(2, remedio.getPrincipioAtivo());
			stmt.setString(3, remedio.getFabricante());
			stmt.setString(4, remedio.getDosagem());
			stmt.setString(5, remedio.getFormaFarmaceutica());
			stmt.setInt(6, remedio.getQtdEmbalagem());
			stmt.setString(7, remedio.getObservacao());
			stmt.setString(8, remedio.getLote());
			stmt.setDate(9, Date.valueOf(remedio.getDataValidade()));
			stmt.setBoolean(10, remedio.isExigeReceita());
			stmt.setBigDecimal(11, remedio.getPreco());
			stmt.setInt(12, remedio.getQuantidadeEstoque());
			stmt.setInt(13, remedio.getEstoqueMinimo());
			stmt.setInt(14, remedio.getId());

			stmt.execute();
		} catch (SQLException e) {
			throw new RuntimeException("Erro ao atualizar: " + e.getMessage());
		}
	}

	public void excluir(int id) {
		String sql = "DELETE FROM remedios WHERE id=?";
		try (Connection conn = ConexaoDB.getConexao();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setInt(1, id);
			stmt.execute();
		} catch (SQLException e) {
			throw new RuntimeException("Erro ao excluir: " + e.getMessage());
		}
	}

	// [NOVEMBER-01] Busca unificada (por ID, Nome ou Princípio Ativo) com ordenação selecionável
	// Por quê: Se o operador digitar um número (ex: "2"), busca exato pelo ID; se digitar texto,
	// filtra por nome/princípio ativo. A ordenação usa whitelist fixa para impedir SQL Injection.
	public List<Remedio> buscar(String termo, String ordenarPor) {
		// Whitelist segura para a cláusula ORDER BY
		String clausulaOrder = "ID".equalsIgnoreCase(ordenarPor) ? "ORDER BY id ASC" : "ORDER BY nome ASC";

		String termoLimpo = (termo == null) ? "" : termo.trim();
		boolean buscaPorId = termoLimpo.matches("\\d+"); // Verifica se o texto contém apenas dígitos (ex: "1", "15")

		String sql;
		if (buscaPorId) {
			sql = "SELECT * FROM remedios WHERE id = ? OR nome LIKE ? " + clausulaOrder;
		} else {
			sql = "SELECT * FROM remedios WHERE nome LIKE ? OR principio_ativo LIKE ? " + clausulaOrder;
		}

		List<Remedio> lista = new ArrayList<>();

		try (Connection conn = ConexaoDB.getConexao();
			 PreparedStatement stmt = conn.prepareStatement(sql)) {

			if (buscaPorId) {
				stmt.setInt(1, Integer.parseInt(termoLimpo));
				stmt.setString(2, "%" + termoLimpo + "%");
			} else {
				String filtro = "%" + termoLimpo + "%";
				stmt.setString(1, filtro);
				stmt.setString(2, filtro);
			}

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					Remedio r = new Remedio();
					r.setId(rs.getInt("id"));
					r.setNome(rs.getString("nome"));
					r.setPrincipioAtivo(rs.getString("principio_ativo"));
					r.setFabricante(rs.getString("fabricante"));
					r.setDosagem(rs.getString("dosagem"));
					r.setFormaFarmaceutica(rs.getString("forma_farmaceutica"));
					r.setQtdEmbalagem(rs.getInt("qtd_embalagem"));
					r.setObservacao(rs.getString("observacao"));
					r.setLote(rs.getString("lote"));

					Date val = rs.getDate("data_validade");
					if (val != null) {
						r.setDataValidade(val.toLocalDate());
					}

					r.setExigeReceita(rs.getBoolean("exige_receita"));
					r.setPreco(rs.getBigDecimal("preco"));
					r.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
					r.setEstoqueMinimo(rs.getInt("estoque_minimo"));

					lista.add(r);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("Erro ao buscar medicamentos: " + e.getMessage(), e);
		}
		return lista;
	}
}
