package persistencia;

import dados.Cliente;
import dados.Pedido;
import dados.enums.FormaDePagamento;
import dados.enums.Periodo;
import dados.enums.StatusPedido;
import dados.enums.TipoDeServico;
import exceptions.InsertException;
import exceptions.SelectException;
import exceptions.UpdateException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class PedidoDAO {
    private static final PedidoDAO instance = new PedidoDAO();

    private PedidoDAO() {
    }

    public static PedidoDAO getInstance() {
        return instance;
    }

    public void insert(Pedido p) throws InsertException {
        Integer idColeta = EnderecoDAO.getInstance().insert(p.getEnderecoDeColeta());
        Integer idEntrega = EnderecoDAO.getInstance().insert(p.getEnderecoDeEntrega());
        try {
            Conexao.executar("insert into pedido(numero, data_solicitacao, documento_cliente, id_endereco_coleta, contato_local, data_agendada_coleta, periodo, descricao_carga, peso_total, volume_total, valor_declarado, id_endereco_entrega, contato_destino, prazo_entrega, tipo_servico, valor_frete, forma_pagamento, status) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    p.getNumero(), p.getDataDeSolicitacao(), p.getCliente().getPessoa().getDocumento(), idColeta,
                    p.getContatoNoLocal(), p.getDataAgendadaPraColeta(), p.getPeriodo(), p.getDescricaoDaCarga(),
                    p.getPesoTotal(), p.getVolumeTotal(), p.getValorDeclarado(), idEntrega, p.getContatoNoDestino(),
                    p.getPrazoDeEntrega(), p.getTipoDeServico(), p.getValorFrete(), p.getFormaDePagamento(), p.getStatusPedido());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir o pedido.", e);
        }
    }

    public void update(Pedido p) throws UpdateException {
        try {
            Conexao.executar("update pedido set peso_total = ?, volume_total = ?, valor_declarado = ?, valor_frete = ?, status = ? where numero = ?",
                    p.getPesoTotal(), p.getVolumeTotal(), p.getValorDeclarado(), p.getValorFrete(), p.getStatusPedido(), p.getNumero());
        } catch (SQLException e) {
            throw new UpdateException("Erro ao atualizar o pedido.", e);
        }
    }

    public ArrayList<Pedido> selectAll(ArrayList<Cliente> clientes) throws SelectException {
        try {
            return Conexao.consultar("select * from pedido order by numero", r -> {
                int numero = r.getInt("numero");
                String documento = r.getString("documento_cliente");
                Cliente cliente = clientes.stream()
                        .filter(c -> c.getPessoa().getDocumento().equals(documento)).findFirst().orElse(null);
                Pedido p = new Pedido(numero, r.getObject("data_solicitacao", LocalDate.class), cliente,
                        EnderecoDAO.getInstance().select(r.getObject("id_endereco_coleta", Integer.class)),
                        r.getString("contato_local"), r.getObject("data_agendada_coleta", LocalDate.class),
                        Periodo.valueOf(r.getString("periodo")), r.getString("descricao_carga"), r.getDouble("valor_declarado"),
                        EnderecoDAO.getInstance().select(r.getObject("id_endereco_entrega", Integer.class)),
                        r.getString("contato_destino"), r.getObject("prazo_entrega", LocalDate.class),
                        TipoDeServico.valueOf(r.getString("tipo_servico")), FormaDePagamento.valueOf(r.getString("forma_pagamento")));
                p.setPesoTotal(r.getDouble("peso_total"));
                p.setVolumeTotal(r.getDouble("volume_total"));
                p.setValorFrete(r.getDouble("valor_frete"));
                p.setStatusPedido(StatusPedido.valueOf(r.getString("status")));
                p.setItens(ItemDAO.getInstance().selectByPedido(numero));
                p.setEventos(EventoDAO.getInstance().selectByPedido(numero));
                p.setFalhasNaEntrega(FalhaNaEntregaDAO.getInstance().selectByPedido(numero));
                p.setEntrega(EntregaDAO.getInstance().selectByPedido(numero));
                return p;
            });
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar os pedidos.", e);
        }
    }
}
