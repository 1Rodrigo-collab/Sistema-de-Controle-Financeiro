package financeiro;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class TransacaoPanel extends JPanel {

    private final GerenciadorFinanceiro gerenciador;
    private final Runnable onAtualizar;

    private JTextField campoDescricao;
    private JTextField campoValor;
    private JComboBox<String> comboTipo;
    private JComboBox<String> comboCategoria;
    private JTextField campoData;

    private static final String[] CATEGORIAS = {
        "Alimentação", "Moradia", "Transporte", "Saúde", "Educação",
        "Lazer", "Salário", "Freelance", "Investimento", "Outros"
    };

    public TransacaoPanel(GerenciadorFinanceiro gerenciador, Runnable onAtualizar) {
        this.gerenciador = gerenciador;
        this.onAtualizar = onAtualizar;
        configurarLayout();
    }

    private void configurarLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Nova Transação",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)));
        setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Descrição
        addLabel(formPanel, gbc, "Descrição:", 0);
        campoDescricao = new JTextField(20);
        addField(formPanel, gbc, campoDescricao, 0);

        // Valor
        addLabel(formPanel, gbc, "Valor (R$):", 1);
        campoValor = new JTextField(10);
        addField(formPanel, gbc, campoValor, 1);

        // Tipo
        addLabel(formPanel, gbc, "Tipo:", 2);
        comboTipo = new JComboBox<>(new String[]{"RECEITA", "DESPESA"});
        comboTipo.setBackground(Color.WHITE);
        addField(formPanel, gbc, comboTipo, 2);

        // Categoria
        addLabel(formPanel, gbc, "Categoria:", 3);
        comboCategoria = new JComboBox<>(CATEGORIAS);
        comboCategoria.setBackground(Color.WHITE);
        addField(formPanel, gbc, comboCategoria, 3);

        // Data
        addLabel(formPanel, gbc, "Data (dd/MM/yyyy):", 4);
        campoData = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        addField(formPanel, gbc, campoData, 4);

        add(formPanel, BorderLayout.CENTER);

        // Botões
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 10));

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.setFocusPainted(false);
        btnLimpar.addActionListener(e -> limparCampos());

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.setBackground(new Color(46, 125, 50));
        btnAdicionar.setForeground(Color.WHITE);
        btnAdicionar.setFocusPainted(false);
        btnAdicionar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnAdicionar.addActionListener(e -> adicionarTransacao());

        btnPanel.add(btnLimpar);
        btnPanel.add(btnAdicionar);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void addLabel(JPanel panel, GridBagConstraints gbc, String texto, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel label = new JLabel(texto);
        label.setFont(new Font("SansSerif", Font.PLAIN, 13));
        panel.add(label, gbc);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, JComponent campo, int row) {
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.7;
        if (campo instanceof JTextField tf) {
            tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
            tf.setPreferredSize(new Dimension(200, 28));
        }
        panel.add(campo, gbc);
    }

    private void adicionarTransacao() {
        String descricao = campoDescricao.getText().trim();
        String valorStr = campoValor.getText().trim().replace(",", ".");
        String tipoStr = (String) comboTipo.getSelectedItem();
        String categoria = (String) comboCategoria.getSelectedItem();
        String dataStr = campoData.getText().trim();

        if (descricao.isEmpty() || valorStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha descrição e valor.", "Campos obrigatórios",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(valorStr);
            if (valor <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Valor inválido. Use números positivos.", "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate data;
        try {
            data = LocalDate.parse(dataStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Data inválida. Use o formato dd/MM/yyyy.", "Erro",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Transacao.Tipo tipo = Transacao.Tipo.valueOf(tipoStr);
        Transacao t = new Transacao(descricao, valor, tipo, categoria, data);
        gerenciador.adicionarTransacao(t);

        limparCampos();
        onAtualizar.run();

        JOptionPane.showMessageDialog(this,
                "Transação adicionada com sucesso!", "Sucesso",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void limparCampos() {
        campoDescricao.setText("");
        campoValor.setText("");
        comboTipo.setSelectedIndex(0);
        comboCategoria.setSelectedIndex(0);
        campoData.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }
}
