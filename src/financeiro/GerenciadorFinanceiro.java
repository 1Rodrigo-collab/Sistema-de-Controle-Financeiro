package financeiro;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GerenciadorFinanceiro {

    private List<Transacao> transacoes = new ArrayList<>();
    private static final String ARQUIVO_DADOS = "transacoes.csv";

    public GerenciadorFinanceiro() {
        carregarDados();
    }

    public void adicionarTransacao(Transacao t) {
        transacoes.add(t);
        salvarDados();
    }

    public boolean removerTransacao(int id) {
        boolean removido = transacoes.removeIf(t -> t.getId() == id);
        if (removido) salvarDados();
        return removido;
    }

    public List<Transacao> getTransacoes() {
        return new ArrayList<>(transacoes);
    }

    public List<Transacao> filtrarPorTipo(Transacao.Tipo tipo) {
        return transacoes.stream()
                .filter(t -> t.getTipo() == tipo)
                .collect(Collectors.toList());
    }

    public List<Transacao> filtrarPorCategoria(String categoria) {
        return transacoes.stream()
                .filter(t -> t.getCategoria().equalsIgnoreCase(categoria))
                .collect(Collectors.toList());
    }

    public double getTotalReceitas() {
        return transacoes.stream()
                .filter(t -> t.getTipo() == Transacao.Tipo.RECEITA)
                .mapToDouble(Transacao::getValor)
                .sum();
    }

    public double getTotalDespesas() {
        return transacoes.stream()
                .filter(t -> t.getTipo() == Transacao.Tipo.DESPESA)
                .mapToDouble(Transacao::getValor)
                .sum();
    }

    public double getSaldo() {
        return getTotalReceitas() - getTotalDespesas();
    }

    public List<String> getCategorias() {
        return transacoes.stream()
                .map(Transacao::getCategoria)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private void salvarDados() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO_DADOS))) {
            pw.println("id;descricao;valor;tipo;categoria;data");
            for (Transacao t : transacoes) {
                pw.printf("%d;%s;%.2f;%s;%s;%s%n",
                        t.getId(), t.getDescricao(), t.getValor(),
                        t.getTipo(), t.getCategoria(), t.getData());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar dados: " + e.getMessage());
        }
    }

    private void carregarDados() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (!arquivo.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha = br.readLine(); // header
            while ((linha = br.readLine()) != null) {
                String[] partes = linha.split(";");
                if (partes.length < 6) continue;
                String descricao = partes[1];
                double valor = Double.parseDouble(partes[2].replace(",", "."));
                Transacao.Tipo tipo = Transacao.Tipo.valueOf(partes[3]);
                String categoria = partes[4];
                LocalDate data = LocalDate.parse(partes[5]);
                transacoes.add(new Transacao(descricao, valor, tipo, categoria, data));
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar dados: " + e.getMessage());
        }
    }
}
