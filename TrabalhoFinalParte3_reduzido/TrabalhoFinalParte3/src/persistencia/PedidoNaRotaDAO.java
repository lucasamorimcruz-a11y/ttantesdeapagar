package persistencia;

import dados.Pedido;
import dados.PedidoNaRota;
import dados.Rota;
import exceptions.InsertException;
import exceptions.SelectException;
import exceptions.UpdateException;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class PedidoNaRotaDAO {
    private static final PedidoNaRotaDAO instance = new PedidoNaRotaDAO();

    private PedidoNaRotaDAO() {
    }

    public static PedidoNaRotaDAO getInstance() {
        return instance;
    }

    public void insert(Rota rota, PedidoNaRota p) throws InsertException {
        try {
            Conexao.executar("insert into pedido_na_rota(numero_rota, numero_pedido, sequencia_entrega, horario_previsto, horario_real) values (?, ?, ?, ?, ?)",
                    rota.getNumero(), p.getPedido().getNumero(), p.getSequenciaEntrega(), p.getHorarioPrevistoDeEntrega(), p.getHorarioRealDeEntrega());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir o pedido na rota.", e);
        }
    }

    public void update(Rota rota, PedidoNaRota p) throws UpdateException {
        try {
            Conexao.executar("update pedido_na_rota set sequencia_entrega = ?, horario_previsto = ?, horario_real = ? where numero_rota = ? and numero_pedido = ?",
                    p.getSequenciaEntrega(), p.getHorarioPrevistoDeEntrega(), p.getHorarioRealDeEntrega(), rota.getNumero(), p.getPedido().getNumero());
        } catch (SQLException e) {
            throw new UpdateException("Erro ao atualizar o pedido na rota.", e);
        }
    }

    public ArrayList<PedidoNaRota> selectByRota(int numeroRota, ArrayList<Pedido> pedidos) throws SelectException {
        try {
            return Conexao.consultar("select * from pedido_na_rota where numero_rota = ? order by sequencia_entrega", r -> {
                int numeroPedido = r.getInt("numero_pedido");
                Pedido pedido = pedidos.stream().filter(p -> p.getNumero() == numeroPedido).findFirst().orElse(null);
                PedidoNaRota parada = new PedidoNaRota(r.getInt("sequencia_entrega"), pedido,
                        r.getObject("horario_previsto", LocalDateTime.class));
                parada.setHorarioRealDeEntrega(r.getObject("horario_real", LocalDateTime.class));
                return parada;
            }, numeroRota);
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar os pedidos da rota.", e);
        }
    }
}
