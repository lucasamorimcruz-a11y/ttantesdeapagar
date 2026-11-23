package persistencia;

import dados.ConhecimentoTransporte;
import dados.Pedido;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ConhecimentoDAO {
    private static final ConhecimentoDAO instance = new ConhecimentoDAO();

    private ConhecimentoDAO() {
    }

    public static ConhecimentoDAO getInstance() {
        return instance;
    }

    public void insert(ConhecimentoTransporte c) throws InsertException {
        try {
            Conexao.executar("insert into conhecimento(numero, numero_pedido, data_emissao, remetente, destinatario, discriminacao_carga, valor_frete, impostos, seguro_contratado, valor_seguro, nota_fiscal) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    c.getNumero(), c.getPedido().getNumero(), c.getDataEmissao(), c.getRemetente(), c.getDestinatario(),
                    c.getDescriminacaoCarga(), c.getValorFrete(), c.getImpostos(), c.isSeguroContratado(),
                    c.getValorSeguro(), c.getNotaFiscal());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir o conhecimento de transporte.", e);
        }
    }

    public ArrayList<ConhecimentoTransporte> selectAll(ArrayList<Pedido> pedidos) throws SelectException {
        try {
            return Conexao.consultar("select * from conhecimento order by numero", r -> {
                int numeroPedido = r.getInt("numero_pedido");
                Pedido pedido = pedidos.stream().filter(p -> p.getNumero() == numeroPedido).findFirst().orElse(null);
                return new ConhecimentoTransporte(r.getInt("numero"), r.getObject("data_emissao", LocalDate.class),
                        r.getString("remetente"), r.getString("destinatario"), r.getString("discriminacao_carga"),
                        r.getFloat("valor_frete"), r.getFloat("impostos"), r.getBoolean("seguro_contratado"),
                        r.getFloat("valor_seguro"), r.getString("nota_fiscal"), pedido);
            });
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar os conhecimentos de transporte.", e);
        }
    }
}
