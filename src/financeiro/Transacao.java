package financeiro;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Transacao {

    public enum Tipo { RECEITA, DESPESA }

    private static int contadorId = 1;

    private int id;
    private String descricao;
    private double valor;
    private Tipo tipo;
    private String categoria;
    private LocalDate data;

    public Transacao(String descricao, double valor, Tipo tipo, String categoria, LocalDate data) {
        this.id = contadorId++;
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
        this.categoria = categoria;
        this.data = data;
    }

    public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public Tipo getTipo() { return tipo; }
    public String getCategoria() { return categoria; }
    public LocalDate getData() { return data; }

    public String getDataFormatada() {
        return data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public double getValorSinalizado() {
        return tipo == Tipo.RECEITA ? valor : -valor;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | R$ %.2f | %s | %s",
                id, descricao, tipo, valor, categoria, getDataFormatada());
    }
}
