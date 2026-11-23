package persistencia;

import dados.EventoDeRastreamento;
import dados.Pedido;
import dados.enums.TipoDeEvento;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

public class EventoDAO {
    private static final EventoDAO instance = new EventoDAO();

    private EventoDAO() {
    }

    public static EventoDAO getInstance() {
        return instance;
    }

    public void insert(Pedido pedido, EventoDeRastreamento e) throws InsertException {
        try {
            Conexao.executar("insert into evento(id, numero_pedido, data, hora, tipo, localizacao, descricao, foto) values (?, ?, ?, ?, ?, ?, ?, ?)",
                    Conexao.proximoValor("id_evento"), pedido.getNumero(), e.getData(), e.getHora(), e.getTipo(),
                    e.getLocalizacao(), e.getDescricao(), e.getFotoComprobatoria());
        } catch (SQLException ex) {
            throw new InsertException("Erro ao inserir o evento de rastreamento.", ex);
        }
    }

    public ArrayList<EventoDeRastreamento> selectByPedido(int numeroPedido) throws SelectException {
        try {
            return Conexao.consultar("select * from evento where numero_pedido = ? order by id",
                    r -> new EventoDeRastreamento(r.getObject("data", LocalDate.class), r.getObject("hora", LocalTime.class),
                            TipoDeEvento.valueOf(r.getString("tipo")), r.getString("localizacao"),
                            r.getString("descricao"), r.getString("foto")), numeroPedido);
        } catch (SQLException ex) {
            throw new SelectException("Erro ao buscar os eventos de rastreamento.", ex);
        }
    }
}
