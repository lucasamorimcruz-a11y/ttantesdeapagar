package dados;

import dados.enums.StatusVeiculo;
import dados.enums.TipoDeVeiculo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class Veiculo {
    private String placa;
    private String marca;
    private String modelo;
    private int anoDeFabricacao;
    private double capacidadeEmQuilos;
    private double capacidadeEmMetroCubicos;
    private double quilometragemAtual;
    private LocalDate dataDeAquisicao;
    private LocalDate dataProximaManuntencao;
    private TipoDeVeiculo tipoDeVeiculo;
    private StatusVeiculo statusVeiculo;
    private ArrayList<Manutencao> manutencoes;

    public Veiculo(String placa, String marca, String modelo, int anoDeFabricacao, double capacidadeEmQuilos, double capacidadeEmMetroCubicos, double quilometragemAtual, LocalDate dataDeAquisicao, LocalDate dataProximaManuntencao, TipoDeVeiculo tipoDeVeiculo, StatusVeiculo statusVeiculo, ArrayList<Manutencao> manutencoes) {
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.anoDeFabricacao = anoDeFabricacao;
        this.capacidadeEmQuilos = capacidadeEmQuilos;
        this.capacidadeEmMetroCubicos = capacidadeEmMetroCubicos;
        this.quilometragemAtual = quilometragemAtual;
        this.dataDeAquisicao = dataDeAquisicao;
        this.dataProximaManuntencao = dataProximaManuntencao;
        this.tipoDeVeiculo = tipoDeVeiculo;
        this.statusVeiculo = statusVeiculo;
        if (manutencoes != null) {
            this.manutencoes = manutencoes;
        } else {
            this.manutencoes = new ArrayList<>();
        }
    }

    public String getPlaca() {
        return placa;
    }

    public String getMarca() {
        return marca;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAnoDeFabricacao() {
        return anoDeFabricacao;
    }

    public double getCapacidadeEmQuilos() {
        return capacidadeEmQuilos;
    }

    public double getCapacidadeEmMetroCubicos() {
        return capacidadeEmMetroCubicos;
    }

    public double getQuilometragemAtual() {
        return quilometragemAtual;
    }

    public void setQuilometragemAtual(double quilometragemAtual) {
        this.quilometragemAtual = quilometragemAtual;
    }

    public LocalDate getDataDeAquisicao() {
        return dataDeAquisicao;
    }

    public LocalDate getDataProximaManuntencao() {
        return dataProximaManuntencao;
    }

    public void setDataProximaManuntencao(LocalDate dataProximaManuntencao) {
        this.dataProximaManuntencao = dataProximaManuntencao;
    }

    public TipoDeVeiculo getTipoDeVeiculo() {
        return tipoDeVeiculo;
    }

    public StatusVeiculo getStatusVeiculo() {
        return statusVeiculo;
    }

    public void setStatusVeiculo(StatusVeiculo statusVeiculo) {
        this.statusVeiculo = statusVeiculo;
    }

    public ArrayList<Manutencao> getManutencoes() {
        return manutencoes;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Veiculo && Objects.equals(placa, ((Veiculo) o).placa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(placa);
    }

    @Override
    public String toString() {
        return placa + " - " + marca + " " + modelo + " (" + tipoDeVeiculo + ")";
    }
}
