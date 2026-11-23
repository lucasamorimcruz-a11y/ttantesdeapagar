package apresentacao;

import dados.Pedido;

import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ModeloTabela<T> extends AbstractTableModel {
    private final String[] colunas;
    private final Function<T, Object[]> linha;
    private List<T> itens = new ArrayList<>();

    public ModeloTabela(String[] colunas, Function<T, Object[]> linha) {
        this.colunas = colunas;
        this.linha = linha;
    }

    public static ModeloTabela<Pedido> pedidos() {
        return new ModeloTabela<>(
                new String[]{"Nº", "Cliente", "Solicitação", "Coleta agendada", "Serviço", "Peso (kg)", "Volume (m³)", "Frete", "Prazo de entrega", "Status"},
                p -> new Object[]{p.getNumero(), p.getCliente().getPessoa().getNome(), Conversor.formatar(p.getDataDeSolicitacao()),
                        Conversor.formatar(p.getDataAgendadaPraColeta()), p.getTipoDeServico(), p.getPesoTotal(),
                        Conversor.numero(p.getVolumeTotal()), Conversor.moeda(p.getValorFrete()),
                        Conversor.formatar(p.getPrazoDeEntrega()), p.getStatusPedido()});
    }


    public void setItens (List<T> itens){
        this.itens = itens;
        fireTableDataChanged();
    }

    // Troca os itens mantendo selecionada a mesma linha, se o objeto continuar na lista.
    public void atualizar(JTable tabela, List<T> novos) {
        T anterior = selecionado(tabela);
        setItens(novos);
        selecionar(tabela, anterior);
    }

    public void selecionar(JTable tabela, T item) {
        int posicao = item == null ? -1 : itens.indexOf(item);
        if (posicao >= 0) {
            tabela.setRowSelectionInterval(posicao, posicao);
        }
    }

    public T selecionado(JTable tabela) {
        int posicao = tabela.getSelectedRow();
        return posicao < 0 ? null : itens.get(posicao);
    }

    @Override
    public int getRowCount() {
        return itens.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return colunas[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        return this.linha.apply(itens.get(linha))[coluna];
    }
}
