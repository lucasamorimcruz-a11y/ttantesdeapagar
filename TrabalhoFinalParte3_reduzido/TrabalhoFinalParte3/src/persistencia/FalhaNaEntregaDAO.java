package persistencia;

import dados.FalhaNaEntrega;
import dados.Pedido;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.util.ArrayList;

public class FalhaNaEntregaDAO {
    private static final FalhaNaEntregaDAO instance = new FalhaNaEntregaDAO();

    private FalhaNaEntregaDAO() {
    }

    public static FalhaNaEntregaDAO getInstance() {
        return instance;
    }

    public void insert(Pedido pedido, FalhaNaEntrega f) throws InsertException {
        try {
            Conexao.executar("insert into falha_entrega(id, numero_pedido, motivo, nova_tentativa) values (?, ?, ?, ?)",
                    Conexao.proximoValor("id_falha"), pedido.getNumero(), f.getMotivo(), f.isNovaTentativa());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir a falha na entrega.", e);
        }
    }

    public ArrayList<FalhaNaEntrega> selectByPedido(int numeroPedido) throws SelectException {
        try {
            return Conexao.consultar("select * from falha_entrega where numero_pedido = ? order by id",
                    r -> new FalhaNaEntrega(r.getString("motivo"), r.getBoolean("nova_tentativa")), numeroPedido);
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar as falhas na entrega.", e);
        }
    }
}
