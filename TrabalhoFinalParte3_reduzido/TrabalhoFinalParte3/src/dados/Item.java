package dados;

public class Item {
    private String tipoDeEmbalagem;
    private float peso;
    private float dimensao;
    private String descricao;

    public Item(String tipoDeEmbalagem, float peso, float dimensao, String descricao) {
        this.tipoDeEmbalagem = tipoDeEmbalagem;
        this.peso = peso;
        this.dimensao = dimensao;
        this.descricao = descricao;
    }

    public String getTipoDeEmbalagem() {
        return tipoDeEmbalagem;
    }

    public float getPeso() {
        return peso;
    }

    public float getDimensao() {
        return dimensao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
