package dados;
import dados.enums.TipoDeManutencao;

import java.time.LocalDate;

public class Manutencao {
    private LocalDate dataDaManutencao;
    private TipoDeManutencao tipoDeManutencao;
    private double quilometragem;
    private String descricaoDosServicos;
    private String pecasTrocadas;
    private String oficina;
    private double valorTotal;
    private LocalDate proximaManutencao;

    public Manutencao(LocalDate dataDaManutencao, TipoDeManutencao tipoDeManutencao, double quilometragem, String descricaoDosServicos, String pecasTrocadas, String oficina, double valorTotal, LocalDate proximaManutencao) {
        this.dataDaManutencao = dataDaManutencao;
        this.tipoDeManutencao = tipoDeManutencao;
        this.quilometragem = quilometragem;
        this.descricaoDosServicos = descricaoDosServicos;
        this.pecasTrocadas = pecasTrocadas;
        this.oficina = oficina;
        this.valorTotal = valorTotal;
        this.proximaManutencao = proximaManutencao;
    }

    public LocalDate getDataDaManutencao() {
        return dataDaManutencao;
    }

    public TipoDeManutencao getTipoDeManutencao() {
        return tipoDeManutencao;
    }

    public double getQuilometragem() {
        return quilometragem;
    }

    public String getDescricaoDosServicos() {
        return descricaoDosServicos;
    }

    public String getPecasTrocadas() {
        return pecasTrocadas;
    }

    public String getOficina() {
        return oficina;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public LocalDate getProximaManutencao() {
        return proximaManutencao;
    }

}
