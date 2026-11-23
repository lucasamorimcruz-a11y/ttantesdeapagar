package persistencia;

import dados.Item;
import dados.Pedido;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.util.ArrayList;

public class ItemDAO {
    private static final ItemDAO instance = new ItemDAO();

    private ItemDAO() {
    }

    public static ItemDAO getInstance() {
        return instance;
    }

    public void insert(Pedido pedido, Item i) throws InsertException {
        try {
            Conexao.executar("insert into item(id, numero_pedido, tipo_embalagem, peso, dimensao, descricao) values (?, ?, ?, ?, ?, ?)",
                    Conexao.proximoValor("id_item"), pedido.getNumero(), i.getTipoDeEmbalagem(), i.getPeso(), i.getDimensao(), i.getDescricao());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir o item.", e);
        }
    }

    public ArrayList<Item> selectByPedido(int numeroPedido) throws SelectException {
        try {
            return Conexao.consultar("select * from item where numero_pedido = ? order by id",
                    r -> new Item(r.getString("tipo_embalagem"), r.getFloat("peso"), r.getFloat("dimensao"), r.getString("descricao")),
                    numeroPedido);
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar os itens.", e);
        }
    }
}
