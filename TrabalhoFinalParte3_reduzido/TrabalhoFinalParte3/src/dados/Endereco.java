package dados;

public class Endereco {
    private int numeroDoLocal;
    private String rua;
    private String bairro;
    private String cidade;
    private String estado;
    private String pontoDeReferencia;

    public Endereco(int numeroDoLocal, String rua, String bairro, String cidade, String estado, String pontoDeReferencia) {
        this.numeroDoLocal = numeroDoLocal;
        this.rua = rua;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado;
        this.pontoDeReferencia = pontoDeReferencia;
    }

    public int getNumeroDoLocal() {
        return numeroDoLocal;
    }

    public String getRua() {
        return rua;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public String getPontoDeReferencia() {
        return pontoDeReferencia;
    }

}
