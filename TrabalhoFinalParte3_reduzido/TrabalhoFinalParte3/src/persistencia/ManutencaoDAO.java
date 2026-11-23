package persistencia;

import dados.Manutencao;
import dados.Veiculo;
import dados.enums.TipoDeManutencao;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class ManutencaoDAO {
    private static final ManutencaoDAO instance = new ManutencaoDAO();

    private ManutencaoDAO() {
    }

    public static ManutencaoDAO getInstance() {
        return instance;
    }

    public void insert(Veiculo veiculo, Manutencao m) throws InsertException {
        try {
            Conexao.executar("insert into manutencao(id, placa, data_manutencao, tipo, quilometragem, descricao_servicos, pecas_trocadas, oficina, valor_total, proxima_manutencao) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Conexao.proximoValor("id_manutencao"), veiculo.getPlaca(), m.getDataDaManutencao(), m.getTipoDeManutencao(),
                    m.getQuilometragem(), m.getDescricaoDosServicos(), m.getPecasTrocadas(), m.getOficina(),
                    m.getValorTotal(), m.getProximaManutencao());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir a manutenção.", e);
        }
    }

    public ArrayList<Manutencao> selectByVeiculo(String placa) throws SelectException {
        try {
            return Conexao.consultar("select * from manutencao where placa = ? order by id",
                    r -> new Manutencao(r.getObject("data_manutencao", LocalDate.class), TipoDeManutencao.valueOf(r.getString("tipo")),
                            r.getDouble("quilometragem"), r.getString("descricao_servicos"), r.getString("pecas_trocadas"),
                            r.getString("oficina"), r.getDouble("valor_total"), r.getObject("proxima_manutencao", LocalDate.class)),
                    placa);
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar as manutenções.", e);
        }
    }
}
