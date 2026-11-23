package dados;

public abstract class Pessoa {
    private String nome;
    private Endereco endereco;
    private String telefone;
    private String email;

    public Pessoa(String nome, Endereco endereco, String telefone, String email) {
        this.nome = nome;
        this.endereco = endereco;
        this.telefone = telefone;
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public abstract String getDocumento();
}
