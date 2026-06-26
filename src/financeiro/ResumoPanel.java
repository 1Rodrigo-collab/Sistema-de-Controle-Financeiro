package financeiro;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ResumoPanel extends JPanel {

    private final GerenciadorFinanceiro gerenciador;

    private JLabel labelSaldo;
    private JLabel labelReceitas;
    private JLabel labelDespesas;
    private GraficoBarras grafico;

    public ResumoPanel(GerenciadorFinanceiro gerenciador) {
        this.gerenciador = gerenciador;
        configurarLayout();
    }

    private void configurarLayout() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(),
                "Resumo",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13)));
        setBackground(Color.WHITE);

        // Cards de valores
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        cardsPanel.setBackground(Color.WHITE);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        labelReceitas = criarCard("Total Receitas", "R$ 0,00", new Color(46, 125, 50));
        labelDespesas = criarCard("Total Despesas", "R$ 0,00", new Color(198, 40, 40));
        labelSaldo = criarCard("Saldo Atual", "R$ 0,00", new Color(13, 71, 161));

        cardsPanel.add(labelReceitas.getParent());
        cardsPanel.add(labelDespesas.getParent());
        cardsPanel.add(labelSaldo.getParent());

        add(cardsPanel, BorderLayout.NORTH);

        // Gráfico
        grafico = new GraficoBarras();
        grafico.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(grafico, BorderLayout.CENTER);

        // Botão de exportar relatório
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        btnPanel.setBackground(Color.WHITE);
        JButton btnRelatorio = new JButton("Exportar Relatório (.txt)");
        btnRelatorio.setFocusPainted(false);
        btnRelatorio.addActionListener(e -> exportarRelatorio());
        btnPanel.add(btnRelatorio);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JLabel criarCard(String titulo, String valor, Color cor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 20));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cor, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTitulo.setForeground(cor.darker());
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblValor.setForeground(cor.darker());
        lblValor.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(4));
        card.add(lblValor);
        return lblValor;
    }

    public void atualizar() {
        double receitas = gerenciador.getTotalReceitas();
        double despesas = gerenciador.getTotalDespesas();
        double saldo = gerenciador.getSaldo();

        labelReceitas.setText(String.format("R$ %.2f", receitas).replace(".", ","));
        labelDespesas.setText(String.format("R$ %.2f", despesas).replace(".", ","));
        labelSaldo.setText(String.format("R$ %.2f", saldo).replace(".", ","));

        Color corSaldo = saldo >= 0
                ? new Color(27, 94, 32)
                : new Color(183, 28, 28);
        labelSaldo.setForeground(corSaldo);

        grafico.setDados(receitas, despesas);
        grafico.repaint();
    }

    private void exportarRelatorio() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("relatorio_financeiro.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try (java.io.PrintWriter pw = new java.io.PrintWriter(chooser.getSelectedFile())) {
            pw.println("============================================");
            pw.println("      RELATÓRIO FINANCEIRO");
            pw.println("      " + java.time.LocalDate.now());
            pw.println("============================================");
            pw.println();
            pw.printf("Total de Receitas : R$ %.2f%n", gerenciador.getTotalReceitas());
            pw.printf("Total de Despesas : R$ %.2f%n", gerenciador.getTotalDespesas());
            pw.printf("Saldo Atual       : R$ %.2f%n", gerenciador.getSaldo());
            pw.println();
            pw.println("--- LANÇAMENTOS ---");
            for (Transacao t : gerenciador.getTransacoes()) {
                pw.println(t);
            }
            pw.println("============================================");
            JOptionPane.showMessageDialog(this, "Relatório exportado com sucesso!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao exportar: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Gráfico de barras simples desenhado com Graphics2D
    static class GraficoBarras extends JPanel {

        private double receitas = 0;
        private double despesas = 0;

        public GraficoBarras() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(300, 180));
        }

        public void setDados(double receitas, double despesas) {
            this.receitas = receitas;
            this.despesas = despesas;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int margem = 40;
            int alturaDisponivel = h - margem * 2;
            double maximo = Math.max(receitas, despesas);
            if (maximo == 0) maximo = 1;

            int larguraBarra = 70;
            int gapBarra = 40;
            int totalX = (larguraBarra * 2) + gapBarra;
            int startX = (w - totalX) / 2;

            // Linha de base
            g2.setColor(new Color(180, 180, 180));
            g2.drawLine(margem, h - margem, w - margem, h - margem);

            // Barra Receitas
            int altR = (int) (receitas / maximo * alturaDisponivel);
            g2.setColor(new Color(46, 125, 50));
            Shape barR = new RoundRectangle2D.Float(startX, h - margem - altR, larguraBarra, altR, 6, 6);
            g2.fill(barR);

            // Barra Despesas
            int altD = (int) (despesas / maximo * alturaDisponivel);
            g2.setColor(new Color(198, 40, 40));
            Shape barD = new RoundRectangle2D.Float(startX + larguraBarra + gapBarra, h - margem - altD, larguraBarra, altD, 6, 6);
            g2.fill(barD);

            // Labels
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(new Color(27, 94, 32));
            g2.drawString("Receitas", startX + 5, h - margem + 18);

            g2.setColor(new Color(183, 28, 28));
            g2.drawString("Despesas", startX + larguraBarra + gapBarra, h - margem + 18);

            // Valores acima das barras
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(String.format("%.0f", receitas), startX + 10, h - margem - altR - 5);
            g2.drawString(String.format("%.0f", despesas), startX + larguraBarra + gapBarra + 5, h - margem - altD - 5);
        }
    }
}
