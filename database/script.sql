-- 1. Criação e seleção do banco de dados
CREATE DATABASE IF NOT EXISTS farmacia_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE farmacia_db;

-- 2. Tabela de Usuários (Autenticação)
CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(50) NOT NULL
    );

-- Usuário padrão para primeiro acesso
INSERT INTO usuarios (login, senha) VALUES ('admin', '123');

-- 3. Tabela de Medicamentos (Estrutura evoluída completa)
CREATE TABLE IF NOT EXISTS remedios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    principio_ativo VARCHAR(100) NOT NULL DEFAULT 'Não informado',
    fabricante VARCHAR(100) NOT NULL,
    dosagem VARCHAR(30) NOT NULL DEFAULT 'N/A',
    forma_farmaceutica VARCHAR(30) NOT NULL DEFAULT 'Comprimidos',
    qtd_embalagem INT NOT NULL DEFAULT 1,
    observacao VARCHAR(255) NULL,
    lote VARCHAR(40) NOT NULL DEFAULT 'LOTE-001',
    data_validade DATE NOT NULL DEFAULT '2027-12-31',
    exige_receita BOOLEAN NOT NULL DEFAULT FALSE,
    preco DECIMAL(10,2) NOT NULL,
    quantidade_estoque INT NOT NULL,
    estoque_minimo INT NOT NULL DEFAULT 5
    );

-- 4. Massa de dados inicial para testes imediatos
INSERT INTO remedios (nome, principio_ativo, fabricante, dosagem, forma_farmaceutica, qtd_embalagem, observacao, preco, quantidade_estoque) VALUES
('Amoxicilina 500mg', 'Amoxicilina', 'EMS', '500mg', 'Cápsulas', 21, 'Antibiótico - Exige retenção de receita médica.', 34.90, 15),
('Dipirona Monoidratada 500mg', 'Dipirona', 'Medley', '500mg', 'Comprimidos', 20, 'Analgésico e antitérmico. Tomar 1 comp. a cada 6h.', 8.50, 40),
('Loratadina 1mg/ml', 'Loratadina', 'Cimed', '1mg/ml', 'ml', 100, 'Antialérgico xarope. Uso adulto e pediátrico.', 19.75, 25),
('Paracetamol 750mg', 'Paracetamol', 'EMS', '750mg', 'Comprimidos', 20, 'Analgésico e antitérmico. Não exceder 4g ao dia.', 11.20, 60),
('Ibuprofeno 600mg', 'Ibuprofeno', 'Medley', '600mg', 'Comprimidos', 20, 'Anti-inflamatório. Tomar após as refeições.', 16.80, 35),
('Omeprazol 20mg', 'Omeprazol', 'Teuto', '20mg', 'Cápsulas', 28, 'Protetor gástrico. Ingerir em jejum pela manhã.', 14.50, 50);