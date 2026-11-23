package dados;

public class PessoaJuridica extends Pessoa {
    private String cnpj;
    private String razaoSocial;
    private String inscricaoEstadual;
    public PessoaJuridica (String nome, Endereco endereco, String telefone, String email, String cnpj, String razaoSocial, String inscricaoEstadual){
        super (nome, endereco, telefone, email);
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.inscricaoEstadual = inscricaoEstadual;
    }

    @Override
    public String getDocumento() {
        return this.cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public String getInscricaoEstadual() {
        return inscricaoEstadual;
    }

}
