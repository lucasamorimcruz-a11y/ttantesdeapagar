package dados;

import dados.enums.TipoDeDespesa;

import java.time.LocalDate;

public class Despesa {
    private LocalDate data;
    private TipoDeDespesa tipoDeDespesa;
    private double valor;
    private String comprovante;

    public Despesa(LocalDate data, TipoDeDespesa tipoDeDespesa, double valor, String comprovante) {
        this.data = data;
        this.tipoDeDespesa = tipoDeDespesa;
        this.valor = valor;
        this.comprovante = comprovante;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public TipoDeDespesa getTipoDeDespesa() {
        return tipoDeDespesa;
    }

    public double getValor() {
        return valor;
    }

    public String getComprovante() {
        return comprovante;
    }

}
