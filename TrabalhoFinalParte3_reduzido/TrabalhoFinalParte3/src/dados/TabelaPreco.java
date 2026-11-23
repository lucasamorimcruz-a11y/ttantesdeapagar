
package dados;

import dados.enums.Regiao;
import dados.enums.TipoDeServico;

import java.util.Map;

public class TabelaPreco {

    private double valorPorKg;
    private double valorPorKm;
    private double valorMinimo;
    private double descontoContratado;
    private Map<TipoDeServico, Double> fatorPorTipoDeServico;
    private Map <Regiao, Double> fatorPorRegiao;

    public TabelaPreco(double valorPorKg, double valorPorKm, double valorMinimo, double descontoContratado, Map<TipoDeServico, Double> fatorPorTipoDeServico, Map<Regiao, Double> fatorPorRegiao) {
        this.valorPorKg = valorPorKg;
        this.valorPorKm = valorPorKm;
        this.valorMinimo = valorMinimo;
        this.descontoContratado = descontoContratado;
        this.fatorPorTipoDeServico = fatorPorTipoDeServico;
        this.fatorPorRegiao = fatorPorRegiao;
    }

    public double calcularFrete (double peso, double distanciaKm, TipoDeServico tipo, Regiao regiao, boolean clienteContratado){
        double valor = (peso * valorPorKg) + (distanciaKm * valorPorKm);

        valor *= fatorPorTipoDeServico.get(tipo);
        valor *= fatorPorRegiao.get(regiao);

        if (valor < valorMinimo) {
            valor = valorMinimo;
        }

        if (clienteContratado) {
            valor *= (1 - descontoContratado);
        }

        return valor;
    }

    public double getValorPorKg() {
        return valorPorKg;
    }

    public double getValorPorKm() {
        return valorPorKm;
    }

    public double getValorMinimo() {
        return valorMinimo;
    }

    public double getDescontoContratado() {
        return descontoContratado;
    }

    public Map<TipoDeServico, Double> getFatorPorTipoDeServico() {
        return fatorPorTipoDeServico;
    }

    public Map<Regiao, Double> getFatorPorRegiao() {
        return fatorPorRegiao;
    }

}
