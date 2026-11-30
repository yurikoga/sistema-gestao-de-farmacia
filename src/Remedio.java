import java.math.BigDecimal;
import java.time.LocalDate;

public class Remedio {
	// [ALFA-02] Atributos de domínio farmacêutico e controle de estoque
	// Por quê: BigDecimal evita erros de arredondamento monetário e LocalDate facilita cálculos de vencimento.
	private int id;
	private String nome;
	private String principioAtivo = "Não informado";
	private String fabricante;
	private String dosagem = "N/A";
	private String formaFarmaceutica;
	private int qtdEmbalagem = 1;
	private String observacao = "";
	private String lote = "LOTE-001";
	private LocalDate dataValidade = LocalDate.now().plusYears(1);
	private boolean exigeReceita = false;
	private BigDecimal preco;
	private int quantidadeEstoque;
	private int estoqueMinimo = 5;

	public Remedio() {}

	// Método auxiliar de negócio para exibir a apresentação formatada na tabela/interface
	public String getApresentacaoCompleta() {
		return dosagem + " - " + qtdEmbalagem + " " + formaFarmaceutica;
	}

	//GETTER AND SETTER
	public int getEstoqueMinimo() {
		return estoqueMinimo;
	}

	public void setEstoqueMinimo(int estoqueMinimo) {
		this.estoqueMinimo = estoqueMinimo;
	}

	public int getQuantidadeEstoque() {
		return quantidadeEstoque;
	}

	public void setQuantidadeEstoque(int quantidadeEstoque) {
		this.quantidadeEstoque = quantidadeEstoque;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public void setPreco(BigDecimal preco) {
		this.preco = preco;
	}

	public boolean isExigeReceita() {
		return exigeReceita;
	}

	public void setExigeReceita(boolean exigeReceita) {
		this.exigeReceita = exigeReceita;
	}

	public LocalDate getDataValidade() {
		return dataValidade;
	}

	public void setDataValidade(LocalDate dataValidade) {
		this.dataValidade = dataValidade;
	}

	public String getLote() {
		return lote;
	}

	public void setLote(String lote) {
		this.lote = lote;
	}

	public String getObservacao() {
		return observacao;
	}

	public void setObservacao(String observacao) {
		this.observacao = observacao;
	}

	public int getQtdEmbalagem() {
		return qtdEmbalagem;
	}

	public void setQtdEmbalagem(int qtdEmbalagem) {
		this.qtdEmbalagem = qtdEmbalagem;
	}

	public String getFormaFarmaceutica() {
		return formaFarmaceutica;
	}

	public void setFormaFarmaceutica(String formaFarmaceutica) {
		this.formaFarmaceutica = formaFarmaceutica;
	}

	public String getDosagem() {
		return dosagem;
	}

	public void setDosagem(String dosagem) {
		this.dosagem = dosagem;
	}

	public String getFabricante() {
		return fabricante;
	}

	public void setFabricante(String fabricante) {
		this.fabricante = fabricante;
	}

	public String getPrincipioAtivo() {
		return principioAtivo;
	}

	public void setPrincipioAtivo(String principioAtivo) {
		this.principioAtivo = principioAtivo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}
}