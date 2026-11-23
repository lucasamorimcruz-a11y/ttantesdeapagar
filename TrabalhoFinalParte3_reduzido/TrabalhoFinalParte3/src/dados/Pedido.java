package dados;

import dados.enums.*;

import java.time.LocalDate;
import java.util.ArrayList;

public class Pedido {
    private int numero;
    private LocalDate dataDeSolicitacao;
    private String contatoNoLocal;
    private LocalDate dataAgendadaPraColeta;
    private Periodo periodo;
    private String descricaoDaCarga;
    private double pesoTotal;
    private double volumeTotal;
    private double valorDeclarado;
    private String contatoNoDestino;
    private LocalDate prazoDeEntrega;
    private TipoDeServico tipoDeServico;
    private double valorFrete;
    private FormaDePagamento formaDePagamento;
    private StatusPedido statusPedido;
    private Cliente cliente;
    private Endereco enderecoDeEntrega;
    private Endereco enderecoDeColeta;
    private Entrega entrega;
    private ArrayList<Item> itens = new ArrayList<>();
    private ArrayList<EventoDeRastreamento> eventos = new ArrayList<>();
    private ArrayList<FalhaNaEntrega> falhasNaEntrega = new ArrayList<>();


    public Pedido(int numero, LocalDate dataDeSolicitacao, Cliente cliente,
                  Endereco enderecoDeColeta, String contatoNoLocal,
                  LocalDate dataAgendadaPraColeta, Periodo periodo,
                  String descricaoDaCarga, double valorDeclarado,
                  Endereco enderecoDeEntrega, String contatoNoDestino,
                  LocalDate prazoDeEntrega, TipoDeServico tipoDeServico,
                  FormaDePagamento formaDePagamento) {
        this.numero = numero;
        this.dataDeSolicitacao = dataDeSolicitacao;
        this.cliente = cliente;
        this.enderecoDeColeta = enderecoDeColeta;
        this.contatoNoLocal = contatoNoLocal;
        this.dataAgendadaPraColeta = dataAgendadaPraColeta;
        this.periodo = periodo;
        this.descricaoDaCarga = descricaoDaCarga;
        this.valorDeclarado = valorDeclarado;
        this.enderecoDeEntrega = enderecoDeEntrega;
        this.contatoNoDestino = contatoNoDestino;
        this.prazoDeEntrega = prazoDeEntrega;
        this.tipoDeServico = tipoDeServico;
        this.formaDePagamento = formaDePagamento;
        this.statusPedido = StatusPedido.PENDENTE;
    }
    public void adicionarItem(Item item) {
        itens.add(item);
        pesoTotal += item.getPeso();
        volumeTotal += item.getDimensao();
    }

    public void adicionarEvento(EventoDeRastreamento evento) {
        eventos.add(evento);
    }

    public void adicionarFalha(FalhaNaEntrega falha) {
        falhasNaEntrega.add(falha);
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public LocalDate getDataDeSolicitacao() {
        return dataDeSolicitacao;
    }

    public String getContatoNoLocal() {
        return contatoNoLocal;
    }

    public LocalDate getDataAgendadaPraColeta() {
        return dataAgendadaPraColeta;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public String getDescricaoDaCarga() {
        return descricaoDaCarga;
    }

    public double getPesoTotal() {
        return pesoTotal;
    }

    public void setPesoTotal(double pesoTotal) {
        this.pesoTotal = pesoTotal;
    }

    public double getVolumeTotal() {
        return volumeTotal;
    }

    public void setVolumeTotal(double volumeTotal) {
        this.volumeTotal = volumeTotal;
    }

    public double getValorDeclarado() {
        return valorDeclarado;
    }

    public String getContatoNoDestino() {
        return contatoNoDestino;
    }

    public LocalDate getPrazoDeEntrega() {
        return prazoDeEntrega;
    }

    public TipoDeServico getTipoDeServico() {
        return tipoDeServico;
    }

    public double getValorFrete() {
        return valorFrete;
    }

    public void setValorFrete(double valorFrete) {
        this.valorFrete = valorFrete;
    }

    public FormaDePagamento getFormaDePagamento() {
        return formaDePagamento;
    }

    public StatusPedido getStatusPedido() {
        return statusPedido;
    }

    public void setStatusPedido(StatusPedido statusPedido) {
        this.statusPedido = statusPedido;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Endereco getEnderecoDeEntrega() {
        return enderecoDeEntrega;
    }

    public Endereco getEnderecoDeColeta() {
        return enderecoDeColeta;
    }

    public void setEntrega(Entrega entrega) {
        this.entrega = entrega;
    }

    public Entrega getEntrega() {
        return entrega;
    }

    public ArrayList<FalhaNaEntrega> getFalhasNaEntrega() {
        return falhasNaEntrega;
    }

    public ArrayList<Item> getItens() {
        return itens;
    }

    public void setItens(ArrayList<Item> itens) {
        this.itens = itens;
    }

    public ArrayList<EventoDeRastreamento> getEventos() {
        return eventos;
    }

    public void setEventos(ArrayList<EventoDeRastreamento> eventos) {
        this.eventos = eventos;
    }

    public void setFalhasNaEntrega(ArrayList<FalhaNaEntrega> falhasNaEntrega) {
        this.falhasNaEntrega = falhasNaEntrega;
    }

    @Override
    public String toString() {
        return "Pedido nº " + numero + " - " + cliente.getPessoa().getNome() + " - " + descricaoDaCarga;
    }
}
