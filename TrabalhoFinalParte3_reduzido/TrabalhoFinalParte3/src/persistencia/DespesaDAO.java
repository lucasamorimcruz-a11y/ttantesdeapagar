package persistencia;

import dados.Despesa;
import dados.Rota;
import dados.enums.TipoDeDespesa;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class DespesaDAO {
    private static final DespesaDAO instance = new DespesaDAO();

    private DespesaDAO() {
    }

    public static DespesaDAO getInstance() {
        return instance;
    }

    public void insert(Rota rota, Despesa d) throws InsertException {
        try {
            Conexao.executar("insert into despesa(id, numero_rota, data, tipo, valor, comprovante) values (?, ?, ?, ?, ?, ?)",
                    Conexao.proximoValor("id_despesa"), rota.getNumero(), d.getData(), d.getTipoDeDespesa(), d.getValor(), d.getComprovante());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir a despesa.", e);
        }
    }

    public ArrayList<Despesa> selectByRota(int numeroRota) throws SelectException {
        try {
            return Conexao.consultar("select * from despesa where numero_rota = ? order by id",
                    r -> new Despesa(r.getObject("data", LocalDate.class), TipoDeDespesa.valueOf(r.getString("tipo")),
                            r.getDouble("valor"), r.getString("comprovante")), numeroRota);
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar as despesas.", e);
        }
    }
}
