package dados;

import dados.enums.Situacao;
import dados.enums.TipoDeVeiculo;
import dados.enums.TipoDeVinculo;

import java.time.LocalDate;
import java.util.ArrayList;

public class Motorista extends PessoaFisica {
    private String cnhNumero;
    private String cnhCategoria;
    private LocalDate cnhValidade;
    private LocalDate dataDeAdmissao;
    private TipoDeVinculo vinculo;
    private Situacao situacao;
    private ArrayList<TipoDeVeiculo> tipoDeVeiculosDisponiveis;

    public Motorista(String nome, Endereco endereco, String telefone, String email, String cpf,
                     String cnhNumero, String cnhCategoria, LocalDate cnhValidade,
                     LocalDate dataDeAdmissao, TipoDeVinculo vinculo, Situacao situacao,
                     ArrayList<TipoDeVeiculo> tipoDeVeiculosDisponiveis) {
        super(nome, endereco, telefone, email, cpf);
        this.cnhNumero = cnhNumero;
        this.cnhCategoria = cnhCategoria;
        this.cnhValidade = cnhValidade;
        this.dataDeAdmissao = dataDeAdmissao;
        this.vinculo = vinculo;
        this.situacao = situacao;
        this.tipoDeVeiculosDisponiveis = tipoDeVeiculosDisponiveis;
    }

    public boolean podeDirigir(Veiculo veiculo) {
        return tipoDeVeiculosDisponiveis.contains(veiculo.getTipoDeVeiculo());
    }

    public boolean cnhValidaEm(LocalDate data) {
        return cnhValidade != null && !cnhValidade.isBefore(data);
    }

    public String getCnhNumero() {
        return cnhNumero;
    }

    public String getCnhCategoria() {
        return cnhCategoria;
    }

    public LocalDate getCnhValidade() {
        return cnhValidade;
    }

    public LocalDate getDataDeAdmissao() {
        return dataDeAdmissao;
    }

    public TipoDeVinculo getVinculo() {
        return vinculo;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    public ArrayList<TipoDeVeiculo> getTipoDeVeiculosDisponiveis() {
        return tipoDeVeiculosDisponiveis;
    }

    @Override
    public String toString() {
        return getNome() + " - " + getCPF();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Motorista && chave().equals(((Motorista) o).chave());
    }

    @Override
    public int hashCode() {
        return chave().hashCode();
    }

    private String chave() {
        return getCPF() == null ? "" : getCPF().replaceAll("[^0-9A-Za-z]", "").toUpperCase();
    }
}
