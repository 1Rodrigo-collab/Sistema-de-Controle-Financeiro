package financeiro;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class ListaPanel extends JPanel {

    private final GerenciadorFinanceiro gerenciador;
    private final Runnable onAtualizar;

    private DefaultTableModel tableModel;
    private JTable tabela;
    private JComboBox<String> filtroTipo;
    private JLabel labelTotal;

    public ListaPanel(GerenciadorFinanceiro gerenciador, Runnable onAtualizar) {
        this.gerenciador = gerenciador;
        this.onAtualizar = onAtualizar;
        configurarLayout();
    }

    private void configurarLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Lançamentos",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)));
        setBackground(Color.WHITE);

        // Toolbar de filtros
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        toolbar.setBackground(new Color(245, 245, 245));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        toolbar.add(new JLabel("Filtrar:"));
        filtroTipo = new JComboBox<>(new String[]{"Todos", "RECEITA", "DESPESA"});
        filtroTipo.setBackground(Color.WHITE);
        filtroTipo.addActionListener(e -> atualizar());
        toolbar.add(filtroTipo);

        JButton btnRemover = new JButton("Remover selecionado");
        btnRemover.setForeground(new Color(180, 0, 0));
        btnRemover.setFocusPainted(false);
        btnRemover.addActionListener(e -> removerSelecionado());
        toolbar.add(btnRemover);

        labelTotal = new JLabel("0 transações");
        labelTotal.setForeground(Color.GRAY);
        labelTotal.setFont(new Font("SansSerif", Font.ITALIC, 12));
        toolbar.add(Box.createHorizontalStrut(20));
        toolbar.add(labelTotal);

        add(toolbar, BorderLayout.NORTH);

        // Tabela
        String[] colunas = {"ID", "Descrição", "Tipo", "Valor (R$)", "Categoria", "Data"};
        tableModel = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(tableModel);
        tabela.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabela.setRowHeight(26);
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabela.setSelectionBackground(new Color(200, 230, 255));
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setShowGrid(true);

        // Colorir linhas por tipo
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String tipo = (String) table.getValueAt(row, 2);
                    setBackground("RECEITA".equals(tipo)
                            ? new Color(232, 245, 233)
                            : new Color(255, 235, 238));
                }
                setHorizontalAlignment(column == 3 ? RIGHT : LEFT);
                return this;
            }
        });

        // Ajustar larguras
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabela.getColumnModel().getColumn(5).setPreferredWidth(90);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
    }

    public void atualizar() {
        tableModel.setRowCount(0);
        String filtro = (String) filtroTipo.getSelectedItem();
        List<Transacao> lista;

        if ("RECEITA".equals(filtro)) {
            lista = gerenciador.filtrarPorTipo(Transacao.Tipo.RECEITA);
        } else if ("DESPESA".equals(filtro)) {
            lista = gerenciador.filtrarPorTipo(Transacao.Tipo.DESPESA);
        } else {
            lista = gerenciador.getTransacoes();
        }

        for (Transacao t : lista) {
            tableModel.addRow(new Object[]{
                t.getId(),
                t.getDescricao(),
                t.getTipo().name(),
                String.format("%.2f", t.getValor()),
                t.getCategoria(),
                t.getDataFormatada()
            });
        }

        labelTotal.setText(lista.size() + " transação(ões)");
    }

    private void removerSelecionado() {
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada < 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecione uma transação para remover.", "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(linhaSelecionada, 0);
        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Deseja remover a transação #" + id + "?",
                "Confirmar remoção", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            gerenciador.removerTransacao(id);
            onAtualizar.run();
        }
    }
}
