package financeiro;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final GerenciadorFinanceiro gerenciador;
    private ListaPanel listaPanel;
    private ResumoPanel resumoPanel;

    public MainFrame() {
        this.gerenciador = new GerenciadorFinanceiro();
        configurarJanela();
        configurarLayout();
        atualizarTudo();
    }

    private void configurarJanela() {
        setTitle("Sistema de Controle Financeiro");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }

    private void configurarLayout() {
        setLayout(new BorderLayout());

        // Cabeçalho
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 118, 210));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel titulo = new JLabel("💰 Controle Financeiro");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);
        header.add(titulo, BorderLayout.WEST);

        JLabel subtitulo = new JLabel("Gerencie suas receitas e despesas");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(200, 225, 255));
        header.add(subtitulo, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Painel principal com tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Aba 1: Adicionar + Resumo
        JSplitPane splitPainel = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPainel.setDividerLocation(380);
        splitPainel.setResizeWeight(0.4);
        splitPainel.setBorder(BorderFactory.createEmptyBorder());

        TransacaoPanel transacaoPanel = new TransacaoPanel(gerenciador, this::atualizarTudo);
        resumoPanel = new ResumoPanel(gerenciador);

        splitPainel.setLeftComponent(transacaoPanel);
        splitPainel.setRightComponent(resumoPanel);

        tabs.addTab("Nova Transação", splitPainel);

        // Aba 2: Lista
        listaPanel = new ListaPanel(gerenciador, this::atualizarTudo);
        tabs.addTab("Lançamentos", listaPanel);

        add(tabs, BorderLayout.CENTER);

        // Rodapé
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(new Color(245, 245, 245));
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel footerLabel = new JLabel("Dados salvos automaticamente em transacoes.csv");
        footerLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        footerLabel.setForeground(Color.GRAY);
        footer.add(footerLabel);
        add(footer, BorderLayout.SOUTH);
    }

    private void atualizarTudo() {
        listaPanel.atualizar();
        resumoPanel.atualizar();
    }
}
