import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

// [MIKE-01] Modal Administrativo em 2 Colunas com Botões Semânticos e Tabela Ampliada
// Por quê: Reduz a altura vertical do formulário agrupando os campos em 2 colunas,
// diferencia visualmente ações destrutivas (Excluir) de operacionais (Registrar Saída) e aumenta a legibilidade.
public class TelaCrudRemedios extends JDialog {

	private JTextField txtId, txtNome, txtFabricante, txtPreco, txtQuantidade;
	private JTextField txtQtdEmbalagem;
	private JComboBox<String> cbFormaFarmaceutica;
	private JTextField txtObservacao;

	private JTable tabela;
	private DefaultTableModel modeloTabela;
	private RemedioDAO dao;

	public TelaCrudRemedios(JFrame parent) {
		super(parent, "Gerenciar Medicamentos e Estoque", true);
		setSize(960, 680);
		setLocationRelativeTo(parent);
		getContentPane().setBackground(TemaVisual.COR_FUNDO);
		dao = new RemedioDAO();

		JPanel container = new JPanel(new BorderLayout(0, 14));
		container.setBackground(TemaVisual.COR_FUNDO);
		container.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

		// 1. FORMULÁRIO EM 2 COLUNAS (NORTE)
		JPanel painelForm = new JPanel(new GridBagLayout());
		painelForm.setBackground(TemaVisual.COR_CARD);
		painelForm.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder(
						BorderFactory.createLineBorder(TemaVisual.COR_BORDA, 1, true),
						" Dados do Medicamento ",
						0, 0, TemaVisual.FONTE_SUBTITULO, TemaVisual.COR_PRIMARIA
				),
				BorderFactory.createEmptyBorder(12, 16, 16, 16)
		));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 8, 6, 8);
		gbc.fill = GridBagConstraints.HORIZONTAL;

		// Inicialização e estilização dos campos
		txtId = new JTextField(8);
		txtId.setEditable(false);
		txtId.setBackground(new Color(238, 241, 244));
		TemaVisual.estilizarCampoTexto(txtId);

		txtNome = new JTextField(20);
		TemaVisual.estilizarCampoTexto(txtNome);

		txtFabricante = new JTextField(18);
		TemaVisual.estilizarCampoTexto(txtFabricante);

		txtPreco = new JTextField(10);
		TemaVisual.estilizarCampoTexto(txtPreco);

		txtQuantidade = new JTextField(10);
		TemaVisual.estilizarCampoTexto(txtQuantidade);

		txtQtdEmbalagem = new JTextField(6);
		TemaVisual.estilizarCampoTexto(txtQtdEmbalagem);

		cbFormaFarmaceutica = new JComboBox<>(new String[]{
				"Comprimidos", "Cápsulas", "ml", "Doses", "Gotas", "Ampolas"
		});
		cbFormaFarmaceutica.setFont(TemaVisual.FONTE_PADRAO);
		cbFormaFarmaceutica.setPreferredSize(new Dimension(150, 36));

		txtObservacao = new JTextField(25);
		TemaVisual.estilizarCampoTexto(txtObservacao);

		// Linha 0: ID | Nome
		adicionarCampo(painelForm, gbc, 0, 0, "ID:", txtId, 0.2);
		adicionarCampo(painelForm, gbc, 2, 0, "Nome do Remédio:", txtNome, 0.8);

		// Linha 1: Fabricante | Preço
		adicionarCampo(painelForm, gbc, 0, 1, "Fabricante:", txtFabricante, 0.5);
		adicionarCampo(painelForm, gbc, 2, 1, "Preço Unitário (R$):", txtPreco, 0.5);

		// Linha 2: Estoque | Apresentação
		adicionarCampo(painelForm, gbc, 0, 2, "Qtd em Estoque:", txtQuantidade, 0.4);

		JPanel painelApresentacao = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
		painelApresentacao.setBackground(TemaVisual.COR_CARD);
		painelApresentacao.add(txtQtdEmbalagem);
		painelApresentacao.add(cbFormaFarmaceutica);
		adicionarCampo(painelForm, gbc, 2, 2, "Apresentação:", painelApresentacao, 0.6);

		// Linha 3: Observação ocupando toda a largura
		JLabel lblObs = new JLabel("Observação / Posologia:");
		lblObs.setFont(TemaVisual.FONTE_NEGRITO);
		gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; gbc.gridwidth = 1;
		painelForm.add(lblObs, gbc);

		gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1.0; gbc.gridwidth = 3;
		painelForm.add(txtObservacao, gbc);
		gbc.gridwidth = 1;

		// 2. BARRA DE AÇÕES (CENTRO)
		JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
		painelBotoes.setBackground(TemaVisual.COR_FUNDO);

		JButton btnSalvar = new JButton("Cadastrar");
		TemaVisual.estilizarBotao(btnSalvar, TemaVisual.COR_SUCESSO, Color.WHITE);

		JButton btnAtualizar = new JButton("Atualizar");
		TemaVisual.estilizarBotao(btnAtualizar, TemaVisual.COR_PRIMARIA, Color.WHITE);

		JButton btnSaida = new JButton("Registrar Saída (Venda/Doação)");
		TemaVisual.estilizarBotao(btnSaida, TemaVisual.COR_ALERTA, Color.WHITE);

		JButton btnExcluir = new JButton("Excluir");
		TemaVisual.estilizarBotao(btnExcluir, TemaVisual.COR_PERIGO, Color.WHITE);

		JButton btnLimpar = new JButton("Limpar Campos");
		TemaVisual.estilizarBotao(btnLimpar, new Color(226, 230, 234), TemaVisual.COR_TEXTO);

		painelBotoes.add(btnSalvar);
		painelBotoes.add(btnAtualizar);
		painelBotoes.add(btnSaida);
		painelBotoes.add(btnExcluir);
		painelBotoes.add(btnLimpar);

		// 3. BUSCA + TABELA (SUL)
		JPanel painelBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
		painelBusca.setBackground(TemaVisual.COR_CARD);
		JLabel lblBusca = new JLabel("Filtrar na lista (A–Z):");
		lblBusca.setFont(TemaVisual.FONTE_NEGRITO);
		JTextField txtBusca = new JTextField(28);
		TemaVisual.estilizarCampoTexto(txtBusca);
		painelBusca.add(lblBusca);
		painelBusca.add(txtBusca);

		modeloTabela = new DefaultTableModel(
				new Object[]{"ID", "Nome", "Fabricante", "Apresentação", "Preço", "Qtd", "Observação"}, 0
		) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modeloTabela);
		TemaVisual.estilizarTabela(tabela, new int[]{0, 5}, new int[]{4});

		tabela.getColumnModel().getColumn(0).setPreferredWidth(50);
		tabela.getColumnModel().getColumn(1).setPreferredWidth(190);
		tabela.getColumnModel().getColumn(2).setPreferredWidth(150);
		tabela.getColumnModel().getColumn(3).setPreferredWidth(140);
		tabela.getColumnModel().getColumn(4).setPreferredWidth(100);
		tabela.getColumnModel().getColumn(5).setPreferredWidth(70);
		tabela.getColumnModel().getColumn(6).setPreferredWidth(200);

		JScrollPane scrollTabela = new JScrollPane(tabela);
		scrollTabela.getViewport().setBackground(Color.WHITE);

		JPanel painelSul = new JPanel(new BorderLayout());
		painelSul.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA, 1));
		painelSul.add(painelBusca, BorderLayout.NORTH);
		painelSul.add(scrollTabela, BorderLayout.CENTER);

		// 4. MONTAGEM FINAL
		JPanel blocoSuperior = new JPanel(new BorderLayout(0, 8));
		blocoSuperior.setBackground(TemaVisual.COR_FUNDO);
		blocoSuperior.add(painelForm, BorderLayout.NORTH);
		blocoSuperior.add(painelBotoes, BorderLayout.SOUTH);

		container.add(blocoSuperior, BorderLayout.NORTH);
		container.add(painelSul, BorderLayout.CENTER);
		add(container);

		// 5. EVENTOS
		txtBusca.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent evt) {
				filtrarTabela(txtBusca.getText());
			}
		});

		btnSalvar.addActionListener(e -> cadastrar());
		btnAtualizar.addActionListener(e -> atualizar());
		btnExcluir.addActionListener(e -> excluir());
		btnLimpar.addActionListener(e -> limparCampos());
		btnSaida.addActionListener(e -> registrarSaida());

		tabela.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent evt) {
				preencherForm();
			}
		});

		carregarTabela();
	}

	private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int col, int row, String textoLabel, JComponent campo, double peso) {
		JLabel label = new JLabel(textoLabel);
		label.setFont(TemaVisual.FONTE_NEGRITO);
		label.setForeground(TemaVisual.COR_TEXTO);

		gbc.gridx = col;
		gbc.gridy = row;
		gbc.weightx = 0;
		painel.add(label, gbc);

		gbc.gridx = col + 1;
		gbc.gridy = row;
		gbc.weightx = peso;
		painel.add(campo, gbc);
	}

	private void cadastrar() {
		try {
			Remedio r = new Remedio();
			r.setNome(txtNome.getText().trim());
			r.setFabricante(txtFabricante.getText().trim());
			r.setPreco(new BigDecimal(txtPreco.getText().replace("R$", "").trim().replace(",", ".")));
			r.setQuantidadeEstoque(Integer.parseInt(txtQuantidade.getText().trim()));
			r.setQtdEmbalagem(Integer.parseInt(txtQtdEmbalagem.getText().trim()));
			r.setFormaFarmaceutica(cbFormaFarmaceutica.getSelectedItem().toString());
			r.setObservacao(txtObservacao.getText().trim());

			dao.inserir(r);
			JOptionPane.showMessageDialog(this, "Cadastrado com sucesso!");
			limparCampos();
			carregarTabela();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Erro: Verifique os números preenchidos. " + ex.getMessage());
		}
	}

	private void atualizar() {
		if (txtId.getText().isEmpty()) return;
		try {
			Remedio r = new Remedio();
			r.setId(Integer.parseInt(txtId.getText()));
			r.setNome(txtNome.getText().trim());
			r.setFabricante(txtFabricante.getText().trim());
			r.setPreco(new BigDecimal(txtPreco.getText().replace("R$", "").trim().replace(",", ".")));
			r.setQuantidadeEstoque(Integer.parseInt(txtQuantidade.getText().trim()));
			r.setQtdEmbalagem(Integer.parseInt(txtQtdEmbalagem.getText().trim()));
			r.setFormaFarmaceutica(cbFormaFarmaceutica.getSelectedItem().toString());
			r.setObservacao(txtObservacao.getText().trim());

			dao.atualizar(r);
			JOptionPane.showMessageDialog(this, "Atualizado com sucesso!");
			limparCampos();
			carregarTabela();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Erro ao atualizar. " + ex.getMessage());
		}
	}

	private void carregarTabela() {
		filtrarTabela("");
	}

	private void filtrarTabela(String termo) {
		modeloTabela.setRowCount(0);
		List<Remedio> lista = dao.buscarPorNome(termo);
		for (Remedio r : lista) {
			String apresentacao = r.getQtdEmbalagem() + " " + r.getFormaFarmaceutica();
			modeloTabela.addRow(new Object[]{
					r.getId(),
					r.getNome(),
					r.getFabricante(),
					apresentacao,
					String.format("R$ %.2f", r.getPreco()),
					r.getQuantidadeEstoque(),
					r.getObservacao() != null ? r.getObservacao() : ""
			});
		}
	}

	private void preencherForm() {
		int linha = tabela.getSelectedRow();
		if (linha != -1) {
			txtId.setText(modeloTabela.getValueAt(linha, 0).toString());
			txtNome.setText(modeloTabela.getValueAt(linha, 1).toString());
			txtFabricante.setText(modeloTabela.getValueAt(linha, 2).toString());

			String[] partesApres = modeloTabela.getValueAt(linha, 3).toString().split(" ", 2);
			txtQtdEmbalagem.setText(partesApres[0]);
			if (partesApres.length > 1) {
				cbFormaFarmaceutica.setSelectedItem(partesApres[1]);
			}

			txtPreco.setText(modeloTabela.getValueAt(linha, 4).toString().replace("R$", "").trim());
			txtQuantidade.setText(modeloTabela.getValueAt(linha, 5).toString());
			txtObservacao.setText(modeloTabela.getValueAt(linha, 6).toString());
		}
	}

	private void limparCampos() {
		txtId.setText("");
		txtNome.setText("");
		txtFabricante.setText("");
		txtPreco.setText("");
		txtQuantidade.setText("");
		txtQtdEmbalagem.setText("");
		cbFormaFarmaceutica.setSelectedIndex(0);
		txtObservacao.setText("");
		tabela.clearSelection();
	}

	private void excluir() {
		if (txtId.getText().isEmpty()) return;
		int conf = JOptionPane.showConfirmDialog(this, "Deseja excluir este medicamento?", "Aviso", JOptionPane.YES_NO_OPTION);
		if (conf == JOptionPane.YES_OPTION) {
			dao.excluir(Integer.parseInt(txtId.getText()));
			JOptionPane.showMessageDialog(this, "Excluído com sucesso!");
			limparCampos();
			carregarTabela();
		}
	}

	private void registrarSaida() {
		if (txtId.getText().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Selecione um medicamento na tabela primeiro!", "Aviso", JOptionPane.WARNING_MESSAGE);
			return;
		}

		String[] opcoes = {"Venda", "Doação"};
		int tipo = JOptionPane.showOptionDialog(
				this,
				"Selecione o tipo de saída para: " + txtNome.getText(),
				"Saída de Estoque",
				JOptionPane.DEFAULT_OPTION,
				JOptionPane.QUESTION_MESSAGE,
				null,
				opcoes,
				opcoes[0]
		);

		if (tipo == -1) return;

		String inputQtd = JOptionPane.showInputDialog(this, "Quantidade de unidades para " + opcoes[tipo] + ":");
		if (inputQtd == null || inputQtd.trim().isEmpty()) return;

		try {
			int id = Integer.parseInt(txtId.getText());
			int qtdSaida = Integer.parseInt(inputQtd.trim());

			dao.registrarSaidaEstoque(id, qtdSaida);

			JOptionPane.showMessageDialog(this, opcoes[tipo] + " de " + qtdSaida + " unidade(s) registrada com sucesso!");
			limparCampos();
			carregarTabela();
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Digite um número inteiro válido para a quantidade.", "Erro", JOptionPane.ERROR_MESSAGE);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Operação Bloqueada", JOptionPane.ERROR_MESSAGE);
		}
	}
}