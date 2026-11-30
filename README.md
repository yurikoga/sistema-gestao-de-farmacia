# 💊 Sistema de Gestão Farmacêutica (Desktop)

Projeto acadêmico desenvolvido na disciplina de **Programação Orientada a Objetos / Desenvolvimento Desktop** do curso de **Análise e Desenvolvimento de Sistemas (Faculdade Flamingo)**, aplicando arquitetura em camadas, persistência de dados relacional e interface gráfica nativa em Java.

---

## 🎯 Objetivo Educacional

O sistema simula a operação real de balcão e controle de estoque de uma farmácia, consolidando na prática conceitos fundamentais de engenharia de software:
- **Separação de Responsabilidades (Arquitetura em Camadas):** Isolamento entre interface gráfica (`View`), regras/entidades de domínio (`Model`), acesso a dados (`DAO`) e configuração de infraestrutura (`Config`).
- **Persistência Relacional com JDBC:** Comunicação direta entre aplicação Java e banco de dados MySQL utilizando `PreparedStatement` para prevenção contra *SQL Injection* e transações atômicas.
- **Programação Orientada a Eventos:** Construção de interfaces responsivas em **Java Swing** sem dependência de geradores visuais automáticos, aplicando gerenciadores de layout (`BorderLayout`, `GridBagLayout`, `FlowLayout`) e design system centralizado.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java (JDK 17+)
- **Interface Gráfica:** Java Swing / AWT
- **Banco de Dados:** MySQL 8.x
- **Conectividade:** JDBC (`mysql-connector-j`)
- **Persistência de Sessão Local:** `java.util.prefs.Preferences`
- **IDE de Desenvolvimento:** IntelliJ IDEA

---

## ✨ Funcionalidades e Pontos-Chave do Projeto

1. **Autenticação e Sessão de Operador (`TelaLogin` & `TelaCadastro`):**
    - Login validado diretamente no MySQL e cadastro de novos operadores.
    - Armazenamento local do nome do usuário autenticado via `Preferences` (`GerenciadorDados`), exibindo o operador ativo no painel principal.
2. **Painel Operacional de Balcão (`TelaFarmacia`):**
    - Carregamento imediato da listagem completa de medicamentos após o login.
    - **Busca Dinâmica em Tempo Real (`KeyAdapter`):** Filtra instantaneamente conforme o operador digita, aceitando tanto **Nome / Princípio Ativo** quanto **ID numérico**.
    - **Ordenação Selecionável:** Alternância rápida entre **Ordem Alfabética (`A–Z`)** e **ID Crescente** diretamente na consulta SQL (`ORDER BY` protegido por *whitelist*).
3. **Gestão Completa de Medicamentos (`TelaCrudRemedios`):**
    - CRUD completo integrado ao banco de dados com sincronização automática com a tela principal após o fechamento do modal.
    - **Apresentação Farmacêutica Estruturada:** Combinação de quantidade na embalagem + unidade/forma farmacêutica (`Comprimidos`, `Cápsulas`, `ml`, `Doses`, `Gotas`, `Ampolas`) e campo de observação/posologia.
    - **Precisão Monetária:** Uso de `BigDecimal` para valores financeiros (`DECIMAL(10,2)` no MySQL).
4. **Baixa Atômica de Estoque (Venda e Doação):**
    - Fluxo dedicado para registrar saídas do estoque com trava diretamente na instrução SQL (`UPDATE remedios SET quantidade_estoque = quantidade_estoque - ? WHERE id = ? AND quantidade_estoque >= ?`), impedindo saldo negativo.
5. **Padronização Visual (`TemaVisual`):**
    - Classe utilitária centralizando paleta de cores, tipografia confortável para desktop e renderização customizada de `JTable` (linhas zebradas, cabeçalho estilizado e alinhamento semântico por tipo de coluna).

---

## 📂 Estrutura do Projeto

```text
projeto01-farmacia-java/
├── database/
│   └── script.sql              # Script de criação do banco, tabelas e massa de dados inicial
├── lib/
│   └── mysql-connector-j.jar   # Driver JDBC do MySQL
├── src/
│   ├── ConexaoDB.java          # Gerenciamento da conexão JDBC com o MySQL
│   ├── GerenciadorDados.java   # Persistência local do nome do operador logado
│   ├── Remedio.java            # Entidade de domínio (Model/POJO)
│   ├── RemedioDAO.java         # Operações SQL (CRUD, busca dinâmica e baixa de estoque)
│   ├── TemaVisual.java         # Design System (cores, fontes e estilização de componentes)
│   ├── TelaCadastro.java       # Interface de cadastro de novos usuários
│   ├── TelaCrudRemedios.java   # Modal administrativo de cadastro, edição, exclusão e saída
│   ├── TelaFarmacia.java       # Painel principal de consulta rápida (A–Z / ID)
│   ├── TelaLogin.java          # Ponto de entrada da aplicação (método main) e autenticação
│   ├── Usuario.java            # Entidade de domínio de usuário
│   └── UsuarioDAO.java         # Operações SQL de autenticação e cadastro de usuários
├── .gitignore
└── README.md