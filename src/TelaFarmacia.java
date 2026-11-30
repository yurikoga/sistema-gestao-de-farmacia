import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// [LIMA-01 + OSCAR-01] Painel Operacional de Balcão com Busca Unificada (Nome/ID) e Ordenação Dinâmica
public class TelaFarmacia extends JFrame {

	private JTextField txtBusca;
	private JComboBox<String> cbOrdenacao;
	private JLabel lblContador;
	private JTable tabela;
	private DefaultTableModel modeloTabela;
	private RemedioDAO dao;

	public TelaFarmacia() {
		setTitle("Sistema Farmácia - Painel Operacional");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		getContentPane().setBackground(TemaVisual.COR_FUNDO);
		dao = new RemedioDAO();

		// Barra de menus superior
		JMenuBar barraMenu = new JMenuBar();
		barraMenu.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

		JMenu menuRemedios = new JMenu("Medicamentos");
		menuRemedios.setFont(TemaVisual.FONTE_PADRAO);
		JMenuItem itemGerenciar = new JMenuItem("Gerenciar (Cadastrar / Editar / Saída)");
		itemGerenciar.setFont(TemaVisual.FONTE_PADRAO);
		menuRemedios.add(itemGerenciar);

		JMenu menuSistema = new JMenu("Sistema");
		menuSistema.setFont(TemaVisual.FONTE_PADRAO);
		JMenuItem itemSair = new JMenuItem("Sair (Logout)");
		itemSair.setFont(TemaVisual.FONTE_PADRAO);
		menuSistema.add(itemSair);

		barraMenu.add(menuRemedios);
		barraMenu.add(menuSistema);
		setJMenuBar(barraMenu);

		// Container principal
		JPanel painelPrincipal = new JPanel(new BorderLayout(0, 16));
		painelPrincipal.setBackground(TemaVisual.COR_FUNDO);
		painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

		// 1. CABEÇALHO SUPERIOR
		JPanel painelCabecalho = new JPanel(new BorderLayout());
		painelCabecalho.setBackground(TemaVisual.COR_CARD);
		painelCabecalho.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(TemaVisual.COR_BORDA, 1, true),
				BorderFactory.createEmptyBorder(16, 20, 16, 20)
		));

		JPanel painelTitulos = new JPanel();
		painelTitulos.setLayout(new BoxLayout(painelTitulos, BoxLayout.Y_AXIS));
		painelTitulos.setBackground(TemaVisual.COR_CARD);

		JLabel lblTitulo = new JLabel("Consulta de Medicamentos e Estoque");
		lblTitulo.setFont(TemaVisual.FONTE_TITULO);
		lblTitulo.setForeground(TemaVisual.COR_PRIMARIA);

		JLabel lblOperador = new JLabel("Operador conectado: " + GerenciadorDados.carregarNome());
		lblOperador.setFont(TemaVisual.FONTE_PADRAO);
		lblOperador.setForeground(TemaVisual.COR_TEXTO_SUAVE);

		painelTitulos.add(lblTitulo);
		painelTitulos.add(Box.createVerticalStrut(4));
		painelTitulos.add(lblOperador);

		JButton btnAbrirGestao = new JButton("+ Gerenciar Estoque / Cadastros");
		TemaVisual.estilizarBotao(btnAbrirGestao, TemaVisual.COR_PRIMARIA, Color.WHITE);

		painelCabecalho.add(painelTitulos, BorderLayout.WEST);
		painelCabecalho.add(btnAbrirGestao, BorderLayout.EAST);

		// 2. BARRA DE PESQUISA (NOME OU ID) + ORDENAÇÃO + CONTADOR
		JPanel painelBusca = new JPanel(new BorderLayout(12, 0));
		painelBusca.setBackground(TemaVisual.COR_CARD);
		painelBusca.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(TemaVisual.COR_BORDA, 1, true),
				BorderFactory.createEmptyBorder(14, 20, 14, 20)
		));

		JPanel esquerdaBusca = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
		esquerdaBusca.setBackground(TemaVisual.COR_CARD);

		JLabel lblBuscar = new JLabel("Pesquisar (Nome ou ID):");
		lblBuscar.setFont(TemaVisual.FONTE_NEGRITO);
		lblBuscar.setForeground(TemaVisual.COR_TEXTO);

		txtBusca = new JTextField(26);
		TemaVisual.estilizarCampoTexto(txtBusca);

		JLabel lblOrdenar = new JLabel("Ordenar por:");
		lblOrdenar.setFont(TemaVisual.FONTE_NEGRITO);
		lblOrdenar.setForeground(TemaVisual.COR_TEXTO);

		cbOrdenacao = new JComboBox<>(new String[]{"Nome (A–Z)", "ID (Crescente)"});
		cbOrdenacao.setFont(TemaVisual.FONTE_PADRAO);
		cbOrdenacao.setPreferredSize(new Dimension(160, 36));

		JButton btnLimparBusca = new JButton("Limpar");
		TemaVisual.estilizarBotao(btnLimparBusca, new Color(233, 236, 239), TemaVisual.COR_TEXTO);

		esquerdaBusca.add(lblBuscar);
		esquerdaBusca.add(txtBusca);
		esquerdaBusca.add(lblOrdenar);
		esquerdaBusca.add(cbOrdenacao);
		esquerdaBusca.add(btnLimparBusca);

		lblContador = new JLabel("0 medicamentos encontrados");
		lblContador.setFont(TemaVisual.FONTE_PADRAO);
		lblContador.setForeground(TemaVisual.COR_TEXTO_SUAVE);

		painelBusca.add(esquerdaBusca, BorderLayout.WEST);
		painelBusca.add(lblContador, BorderLayout.EAST);

		// Bloco Superior (Cabeçalho + Barra de Busca)
		JPanel blocoNorte = new JPanel(new BorderLayout(0, 14));
		blocoNorte.setBackground(TemaVisual.COR_FUNDO);
		blocoNorte.add(painelCabecalho, BorderLayout.NORTH);
		blocoNorte.add(painelBusca, BorderLayout.SOUTH);

		// 3. TABELA CENTRAL DE CONSULTA
		modeloTabela = new DefaultTableModel(
				new Object[]{"ID", "Nome", "Princípio Ativo", "Fabricante", "Apresentação", "Preço (R$)", "Estoque", "Observação"}, 0
		) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tabela = new JTable(modeloTabela);
		TemaVisual.estilizarTabela(tabela, new int[]{0, 6}, new int[]{5});

		tabela.getColumnModel().getColumn(0).setPreferredWidth(55);   // ID
		tabela.getColumnModel().getColumn(1).setPreferredWidth(210);  // Nome
		tabela.getColumnModel().getColumn(2).setPreferredWidth(180);  // Princípio Ativo
		tabela.getColumnModel().getColumn(3).setPreferredWidth(150);  // Fabricante
		tabela.getColumnModel().getColumn(4).setPreferredWidth(150);  // Apresentação
		tabela.getColumnModel().getColumn(5).setPreferredWidth(110);  // Preço
		tabela.getColumnModel().getColumn(6).setPreferredWidth(90);   // Estoque
		tabela.getColumnModel().getColumn(7).setPreferredWidth(260);  // Observação

		JScrollPane scrollTabela = new JScrollPane(tabela);
		scrollTabela.setBorder(BorderFactory.createLineBorder(TemaVisual.COR_BORDA, 1));
		scrollTabela.getViewport().setBackground(Color.WHITE);

		painelPrincipal.add(blocoNorte, BorderLayout.NORTH);
		painelPrincipal.add(scrollTabela, BorderLayout.CENTER);
		add(painelPrincipal);

		// 4. EVENTOS (todos os componentes já foram instanciados acima)
		txtBusca.addKeyListener(new java.awt.event.KeyAdapter() {
			@Override
			public void keyReleased(java.awt.event.KeyEvent evt) {
				filtrarTabela();
			}
		});

		cbOrdenacao.addActionListener(e -> filtrarTabela());

		btnLimparBusca.addActionListener(e -> {
			txtBusca.setText("");
			cbOrdenacao.setSelectedIndex(0);
			filtrarTabela();
			txtBusca.requestFocus();
		});

		Runnable abrirModalGestao = () -> {
			new TelaCrudRemedios(this).setVisible(true);
			filtrarTabela();
		};

		itemGerenciar.addActionListener(e -> abrirModalGestao.run());
		btnAbrirGestao.addActionListener(e -> abrirModalGestao.run());

		itemSair.addActionListener(e -> {
			int confirm = JOptionPane.showConfirmDialog(this, "Deseja realmente sair?", "Sair", JOptionPane.YES_NO_OPTION);
			if (confirm == JOptionPane.YES_OPTION) {
				new TelaLogin().setVisible(true);
				this.dispose();
			}
		});

		// 5. CARREGAMENTO INICIAL
		filtrarTabela();
	}

	private void filtrarTabela() {
		modeloTabela.setRowCount(0);
		String criterio = (cbOrdenacao.getSelectedIndex() == 1) ? "ID" : "NOME";
		List<Remedio> lista = dao.buscar(txtBusca.getText(), criterio);

		for (Remedio r : lista) {
			String apresentacao = r.getQtdEmbalagem() + " " + r.getFormaFarmaceutica();
			modeloTabela.addRow(new Object[]{
					r.getId(),
					r.getNome(),
					r.getPrincipioAtivo(),
					r.getFabricante(),
					apresentacao,
					String.format("R$ %.2f", r.getPreco()),
					r.getQuantidadeEstoque(),
					r.getObservacao() != null ? r.getObservacao() : ""
			});
		}
		lblContador.setText(lista.size() + (lista.size() == 1 ? " medicamento encontrado" : " medicamentos encontrados"));
	}
}