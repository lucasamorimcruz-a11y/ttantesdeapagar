package dados;

import dados.enums.TipoCliente;

public class Cliente  {
    private Pessoa pessoa;
    private TipoCliente tipoCliente;
    private TabelaPreco tabelaDePreco;
    private double limiteDeCredito;

    public Cliente(Pessoa pessoa, TipoCliente tipoCliente, TabelaPreco tabelaDePreco, double limiteDeCredito) {
        this.pessoa = pessoa;
        this.tipoCliente = tipoCliente;
        this.tabelaDePreco = tabelaDePreco;
        this.limiteDeCredito = limiteDeCredito;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public TipoCliente getTipoCliente() {
        return tipoCliente;
    }

    public TabelaPreco getTabelaDePreco() {
        return tabelaDePreco;
    }

    public double getLimiteDeCredito() {
        return limiteDeCredito;
    }

    @Override
    public String toString() {
        return pessoa.getNome() + " (" + pessoa.getDocumento() + ")";
    }
}
