import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

// [JULIET-01] Centralizador de Design System para Desktop (Paleta, Tipografia e Tabelas)
// Por quê: Garante consistência visual entre todas as telas, fontes confortáveis para monitores
// e leitura rápida na JTable com linhas zebradas e alinhamento semântico.
public class TemaVisual {

	// Paleta clínica limpa e profissional
	public static final Color COR_PRIMARIA = new Color(13, 110, 110);      // Verde-azulado farmácia
	public static final Color COR_PRIMARIA_ESCURA = new Color(9, 82, 82);
	public static final Color COR_FUNDO = new Color(244, 247, 249);        // Cinza-gelo suave
	public static final Color COR_CARD = Color.WHITE;
	public static final Color COR_TEXTO = new Color(33, 37, 41);
	public static final Color COR_TEXTO_SUAVE = new Color(108, 117, 125);
	public static final Color COR_BORDA = new Color(218, 224, 230);
	public static final Color COR_LINHA_ZEBRA = new Color(248, 250, 252);
	public static final Color COR_SELECAO = new Color(214, 238, 238);

	// Cores semânticas para ações
	public static final Color COR_SUCESSO = new Color(25, 135, 84);
	public static final Color COR_ALERTA = new Color(217, 119, 6);
	public static final Color COR_PERIGO = new Color(220, 53, 69);

	// Tipografia confortável para Desktop
	public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
	public static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 15);
	public static final Font FONTE_PADRAO = new Font("Segoe UI", Font.PLAIN, 14);
	public static final Font FONTE_NEGRITO = new Font("Segoe UI", Font.BOLD, 14);
	public static final Font FONTE_TABELA = new Font("Segoe UI", Font.PLAIN, 14);
	public static final Font FONTE_CABECALHO_TABELA = new Font("Segoe UI", Font.BOLD, 14);

	public static void estilizarCampoTexto(JTextField campo) {
		campo.setFont(FONTE_PADRAO);
		campo.setForeground(COR_TEXTO);
		campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 36));
		Border externa = BorderFactory.createLineBorder(COR_BORDA, 1, true);
		Border interna = BorderFactory.createEmptyBorder(5, 10, 5, 10);
		campo.setBorder(BorderFactory.createCompoundBorder(externa, interna));
	}

	public static void estilizarBotao(JButton botao, Color corFundo, Color corTexto) {
		botao.setFont(FONTE_NEGRITO);
		botao.setBackground(corFundo);
		botao.setForeground(corTexto);
		botao.setFocusPainted(false);
		botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
		botao.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
		botao.setOpaque(true);
	}

	public static void estilizarTabela(JTable tabela, int[] colunasCentralizadas, int[] colunasDireita) {
		tabela.setFont(FONTE_TABELA);
		tabela.setRowHeight(34);
		tabela.setShowVerticalLines(false);
		tabela.setGridColor(COR_BORDA);
		tabela.setSelectionBackground(COR_SELECAO);
		tabela.setSelectionForeground(COR_TEXTO);
		tabela.setIntercellSpacing(new Dimension(8, 0));

		JTableHeader header = tabela.getTableHeader();
		header.setFont(FONTE_CABECALHO_TABELA);
		header.setBackground(COR_PRIMARIA);
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
		header.setReorderingAllowed(false);

		// Renderizador com efeito zebrado + alinhamento por coluna
		DefaultTableCellRenderer renderizador = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
														   boolean hasFocus, int row, int column) {
				Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				if (!isSelected) {
					c.setBackground(row % 2 == 0 ? Color.WHITE : COR_LINHA_ZEBRA);
				}
				setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

				int alinhamento = SwingConstants.LEFT;
				for (int col : colunasCentralizadas) {
					if (col == column) alinhamento = SwingConstants.CENTER;
				}
				for (int col : colunasDireita) {
					if (col == column) alinhamento = SwingConstants.RIGHT;
				}
				setHorizontalAlignment(alinhamento);
				return c;
			}
		};

		for (int i = 0; i < tabela.getColumnCount(); i++) {
			tabela.getColumnModel().getColumn(i).setCellRenderer(renderizador);
		}
	}
}