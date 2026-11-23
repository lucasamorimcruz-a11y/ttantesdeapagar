package persistencia;

import dados.Endereco;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;

public class EnderecoDAO {
    private static final EnderecoDAO instance = new EnderecoDAO();

    private EnderecoDAO() {
    }

    public static EnderecoDAO getInstance() {
        return instance;
    }

    public Integer insert(Endereco e) throws InsertException {
        if (e == null) {
            return null;
        }
        try {
            int id = Conexao.proximoValor("id_endereco");
            Conexao.executar("insert into endereco(id, numero_local, rua, bairro, cidade, estado, ponto_referencia) values (?, ?, ?, ?, ?, ?, ?)",
                    id, e.getNumeroDoLocal(), e.getRua(), e.getBairro(), e.getCidade(), e.getEstado(), e.getPontoDeReferencia());
            return id;
        } catch (SQLException ex) {
            throw new InsertException("Erro ao inserir o endereço.", ex);
        }
    }

    public Endereco select(Integer id) throws SelectException {
        if (id == null) {
            return null;
        }
        try {
            return Conexao.consultarUm("select * from endereco where id = ?",
                    r -> new Endereco(r.getInt("numero_local"), r.getString("rua"), r.getString("bairro"),
                            r.getString("cidade"), r.getString("estado"), r.getString("ponto_referencia")), id);
        } catch (SQLException ex) {
            throw new SelectException("Erro ao buscar o endereço.", ex);
        }
    }
}
