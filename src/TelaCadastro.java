import javax.swing.*;
import java.awt.*;

public class TelaCadastro extends JFrame {
	public TelaCadastro() {
		setTitle("Novo Usuário");
		setSize(350, 250);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new GridLayout(4, 1));

		JPanel panelNome = new JPanel();
		panelNome.add(new JLabel("Novo Usuário:"));
		JTextField txtNovoUser = new JTextField(15);
		panelNome.add(txtNovoUser);

		JPanel panelSenha = new JPanel();
		panelSenha.add(new JLabel("Nova Senha:  "));
		JPasswordField txtNovaSenha = new JPasswordField(15);
		panelSenha.add(txtNovaSenha);

		JPanel panelBotoes = new JPanel();
		JButton btnCadastrar = new JButton("Cadastrar");
		JButton btnVoltar = new JButton("Voltar ao Login");
		panelBotoes.add(btnCadastrar);
		panelBotoes.add(btnVoltar);

		add(panelNome);
		add(panelSenha);
		add(panelBotoes);

		// EVENTOS
		btnCadastrar.addActionListener(e -> {
			String login = txtNovoUser.getText();
			String senha = new String(txtNovaSenha.getPassword());

			if(!login.isEmpty() && !senha.isEmpty()) {
				try {
					Usuario u = new Usuario(login, senha);
					new UsuarioDAO().inserir(u);
					JOptionPane.showMessageDialog(this, "Usuário cadastrado com sucesso!");
					new TelaLogin().setVisible(true);
					this.dispose();
				} catch(Exception ex) {
					JOptionPane.showMessageDialog(this, "Erro: " + ex.getMessage());
				}
			} else {
				JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
			}
		});

		btnVoltar.addActionListener(e -> {
			new TelaLogin().setVisible(true);
			this.dispose();
		});
	}
}
