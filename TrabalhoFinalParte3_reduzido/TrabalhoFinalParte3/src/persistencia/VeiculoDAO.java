package persistencia;

import dados.Manutencao;
import dados.Veiculo;
import dados.enums.StatusVeiculo;
import dados.enums.TipoDeVeiculo;
import exceptions.InsertException;
import exceptions.SelectException;
import exceptions.UpdateException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class VeiculoDAO {
    private static final VeiculoDAO instance = new VeiculoDAO();

    private VeiculoDAO() {
    }

    public static VeiculoDAO getInstance() {
        return instance;
    }

    public void insert(Veiculo v) throws InsertException {
        try {
            Conexao.executar("insert into veiculo(placa, marca, modelo, ano_fabricacao, capacidade_quilos, capacidade_m3, quilometragem_atual, data_aquisicao, data_proxima_manutencao, tipo, status) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    v.getPlaca(), v.getMarca(), v.getModelo(), v.getAnoDeFabricacao(), v.getCapacidadeEmQuilos(),
                    v.getCapacidadeEmMetroCubicos(), v.getQuilometragemAtual(), v.getDataDeAquisicao(),
                    v.getDataProximaManuntencao(), v.getTipoDeVeiculo(), v.getStatusVeiculo());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir o veículo.", e);
        }
        for (Manutencao manutencao : v.getManutencoes()) {
            ManutencaoDAO.getInstance().insert(v, manutencao);
        }
    }

    public void update(Veiculo v) throws UpdateException {
        try {
            Conexao.executar("update veiculo set marca = ?, modelo = ?, ano_fabricacao = ?, capacidade_quilos = ?, capacidade_m3 = ?, quilometragem_atual = ?, data_aquisicao = ?, data_proxima_manutencao = ?, tipo = ?, status = ? where placa = ?",
                    v.getMarca(), v.getModelo(), v.getAnoDeFabricacao(), v.getCapacidadeEmQuilos(), v.getCapacidadeEmMetroCubicos(),
                    v.getQuilometragemAtual(), v.getDataDeAquisicao(), v.getDataProximaManuntencao(),
                    v.getTipoDeVeiculo(), v.getStatusVeiculo(), v.getPlaca());
        } catch (SQLException e) {
            throw new UpdateException("Erro ao atualizar o veículo.", e);
        }
    }

    public ArrayList<Veiculo> selectAll() throws SelectException {
        try {
            return Conexao.consultar("select * from veiculo order by placa", r -> new Veiculo(r.getString("placa"),
                    r.getString("marca"), r.getString("modelo"), r.getInt("ano_fabricacao"),
                    r.getDouble("capacidade_quilos"), r.getDouble("capacidade_m3"), r.getDouble("quilometragem_atual"),
                    r.getObject("data_aquisicao", LocalDate.class), r.getObject("data_proxima_manutencao", LocalDate.class),
                    TipoDeVeiculo.valueOf(r.getString("tipo")), StatusVeiculo.valueOf(r.getString("status")),
                    ManutencaoDAO.getInstance().selectByVeiculo(r.getString("placa"))));
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar os veículos.", e);
        }
    }
}
