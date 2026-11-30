import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// [KILO-01] Tela de Login com cartão centralizado e hierarquia visual
// Por quê: Substitui o GridLayout rígido por um painel acolchoado com campos maiores
// e suporte à tecla Enter para agilizar o acesso no desktop.
public class TelaLogin extends JFrame {

	public TelaLogin() {
		setTitle("Sistema Farmácia - Acesso");
		setSize(460, 400);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		getContentPane().setBackground(TemaVisual.COR_FUNDO);
		setLayout(new GridBagLayout());

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(TemaVisual.COR_CARD);
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(TemaVisual.COR_BORDA, 1, true),
				BorderFactory.createEmptyBorder(28, 34, 28, 34)
		));

		JLabel lblTitulo = new JLabel("Sistema Farmácia");
		lblTitulo.setFont(TemaVisual.FONTE_TITULO);
		lblTitulo.setForeground(TemaVisual.COR_PRIMARIA);
		lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblSubtitulo = new JLabel("Faça login para acessar o balcão e o estoque");
		lblSubtitulo.setFont(TemaVisual.FONTE_PADRAO);
		lblSubtitulo.setForeground(TemaVisual.COR_TEXTO_SUAVE);
		lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblUser = new JLabel("Usuário");
		lblUser.setFont(TemaVisual.FONTE_NEGRITO);
		lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

		JTextField txtUsuario = new JTextField(22);
		TemaVisual.estilizarCampoTexto(txtUsuario);
		txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		txtUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblSenha = new JLabel("Senha");
		lblSenha.setFont(TemaVisual.FONTE_NEGRITO);
		lblSenha.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPasswordField txtSenha = new JPasswordField(22);
		TemaVisual.estilizarCampoTexto(txtSenha);
		txtSenha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		txtSenha.setAlignmentX(Component.LEFT_ALIGNMENT);

		JButton btnLogin = new JButton("Entrar no Sistema");
		TemaVisual.estilizarBotao(btnLogin, TemaVisual.COR_PRIMARIA, Color.WHITE);
		btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
		btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
		getRootPane().setDefaultButton(btnLogin); // Permite apertar Enter para logar

		JPanel panelLinks = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
		panelLinks.setBackground(TemaVisual.COR_CARD);
		panelLinks.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel lblEsqueci = new JLabel("<html><u>Esqueci minha senha</u></html>");
		lblEsqueci.setFont(TemaVisual.FONTE_PADRAO);
		lblEsqueci.setForeground(TemaVisual.COR_PRIMARIA);
		lblEsqueci.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JLabel lblCadastro = new JLabel("<html><u>Criar conta</u></html>");
		lblCadastro.setFont(TemaVisual.FONTE_PADRAO);
		lblCadastro.setForeground(TemaVisual.COR_PRIMARIA);
		lblCadastro.setCursor(new Cursor(Cursor.HAND_CURSOR));

		panelLinks.add(lblEsqueci);
		panelLinks.add(new JLabel("|"));
		panelLinks.add(lblCadastro);

		card.add(lblTitulo);
		card.add(Box.createVerticalStrut(4));
		card.add(lblSubtitulo);
		card.add(Box.createVerticalStrut(20));
		card.add(lblUser);
		card.add(Box.createVerticalStrut(6));
		card.add(txtUsuario);
		card.add(Box.createVerticalStrut(14));
		card.add(lblSenha);
		card.add(Box.createVerticalStrut(6));
		card.add(txtSenha);
		card.add(Box.createVerticalStrut(22));
		card.add(btnLogin);
		card.add(Box.createVerticalStrut(16));
		card.add(panelLinks);

		add(card);

		// EVENTOS
		btnLogin.addActionListener(e -> {
			String user = txtUsuario.getText();
			String pass = new String(txtSenha.getPassword());

			UsuarioDAO dao = new UsuarioDAO();
			if (dao.autenticar(user, pass)) {
				GerenciadorDados.salvarNome(user);
				new TelaFarmacia().setVisible(true);
				this.dispose();
			} else {
				JOptionPane.showMessageDialog(this, "Usuário ou senha incorretos!", "Acesso Negado", JOptionPane.ERROR_MESSAGE);
			}
		});

		lblCadastro.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				new TelaCadastro().setVisible(true);
				dispose();
			}
		});

		lblEsqueci.addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent e) {
				JOptionPane.showMessageDialog(null, "Contate o administrador para redefinir a senha.");
			}
		});
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
	}
}