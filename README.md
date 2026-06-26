# Sistema de Controle Financeiro — Java Swing

Aplicação desktop para gerenciar receitas e despesas pessoais.

## Funcionalidades

- Cadastro de transações (receitas e despesas)
- Categorização (Alimentação, Moradia, Transporte, etc.)
- Tabela de lançamentos com filtro por tipo
- Remoção de transações
- Resumo com saldo, total de receitas e despesas
- Gráfico de barras receitas × despesas
- Exportação de relatório em `.txt`
- Persistência automática em `transacoes.csv`

## Estrutura

```
FinanceiroJava/
├── src/
│   └── financeiro/
│       ├── FinanceApp.java          # main()
│       ├── MainFrame.java           # Janela principal
│       ├── TransacaoPanel.java      # Formulário de cadastro
│       ├── ListaPanel.java          # Tabela de lançamentos
│       ├── ResumoPanel.java         # Resumo + gráfico
│       ├── Transacao.java           # Modelo de dados
│       └── GerenciadorFinanceiro.java  # Lógica + persistência
├── run.sh                           # Script de compilação e execução
└── README.md
```

## Como executar

### Via script (Linux/Mac)
```bash
chmod +x run.sh
./run.sh
```

### Manualmente
```bash
mkdir -p bin
javac -d bin $(find src -name "*.java")
java -cp bin financeiro.FinanceApp
```

### Via IDE (IntelliJ / Eclipse / VS Code)
1. Abra a pasta `FinanceiroJava` como projeto
2. Configure o source root como `src/`
3. Execute `FinanceApp.java`

## Requisitos

- Java 17 ou superior (usa records e text blocks)

## Tecnologias

- Java Swing (interface gráfica nativa)
- Java I/O (persistência em CSV)
- Java Streams (filtros e aggregações)
- Graphics2D (gráfico de barras customizado)
