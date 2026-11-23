package persistencia;

import dados.Entrega;
import dados.Pedido;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

public class EntregaDAO {
    private static final EntregaDAO instance = new EntregaDAO();

    private EntregaDAO() {
    }

    public static EntregaDAO getInstance() {
        return instance;
    }

    public void insert(Pedido pedido, Entrega e) throws InsertException {
        try {
            Conexao.executar("insert into entrega(id, numero_pedido, nome_quem_recebeu, documento_identificacao, parentesco_funcao, data, hora, assinatura_ou_foto) values (?, ?, ?, ?, ?, ?, ?, ?)",
                    Conexao.proximoValor("id_entrega"), pedido.getNumero(), e.getNomeDeQuemRecebeu(), e.getDocumentoDeIdentificacao(),
                    e.getParentescoOuFuncao(), e.getData(), e.getHora(), e.getAssinaturaOuFotoDeComprovante());
        } catch (SQLException ex) {
            throw new InsertException("Erro ao inserir a entrega.", ex);
        }
    }

    public Entrega selectByPedido(int numeroPedido) throws SelectException {
        try {
            return Conexao.consultarUm("select * from entrega where numero_pedido = ?",
                    r -> new Entrega(r.getString("nome_quem_recebeu"), r.getString("documento_identificacao"),
                            r.getString("parentesco_funcao"), r.getObject("data", LocalDate.class),
                            r.getObject("hora", LocalTime.class), r.getString("assinatura_ou_foto")),
                    numeroPedido);
        } catch (SQLException ex) {
            throw new SelectException("Erro ao buscar a entrega.", ex);
        }
    }
}
