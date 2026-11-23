package persistencia;

import dados.Motorista;
import dados.Pedido;
import dados.Rota;
import dados.Veiculo;
import dados.enums.StatusRota;
import exceptions.InsertException;
import exceptions.SelectException;
import exceptions.UpdateException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class RotaDAO {
    private static final RotaDAO instance = new RotaDAO();

    private RotaDAO() {
    }

    public static RotaDAO getInstance() {
        return instance;
    }

    public void insert(Rota r) throws InsertException {
        try {
            Conexao.executar("insert into rota(data, placa_veiculo, cpf_motorista, quilometragem_inicial, quilometragem_final, status, numero) values (?, ?, ?, ?, ?, ?, ?)",
                    r.getData(), r.getVeiculoAlocado().getPlaca(), r.getMotoristaResponsavel().getCPF(),
                    r.getQuilometragemInicial(), r.getQuilometragemFinal(), r.getStatus(), r.getNumero());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir a rota.", e);
        }
    }

    public void update(Rota r) throws UpdateException {
        try {
            Conexao.executar("update rota set data = ?, placa_veiculo = ?, cpf_motorista = ?, quilometragem_inicial = ?, quilometragem_final = ?, status = ? where numero = ?",
                    r.getData(), r.getVeiculoAlocado().getPlaca(), r.getMotoristaResponsavel().getCPF(),
                    r.getQuilometragemInicial(), r.getQuilometragemFinal(), r.getStatus(), r.getNumero());
        } catch (SQLException e) {
            throw new UpdateException("Erro ao atualizar a rota.", e);
        }
    }

    public ArrayList<Rota> selectAll(ArrayList<Veiculo> veiculos, ArrayList<Motorista> motoristas, ArrayList<Pedido> pedidos) throws SelectException {
        try {
            return Conexao.consultar("select * from rota order by numero", r -> {
                int numero = r.getInt("numero");
                String placa = r.getString("placa_veiculo");
                String cpf = r.getString("cpf_motorista");
                Veiculo veiculo = veiculos.stream().filter(v -> v.getPlaca().equals(placa)).findFirst().orElse(null);
                Motorista motorista = motoristas.stream().filter(m -> m.getCPF().equals(cpf)).findFirst().orElse(null);
                Rota rota = new Rota(numero, r.getObject("data", LocalDate.class), veiculo, motorista);
                rota.setQuilometragemInicial(r.getDouble("quilometragem_inicial"));
                rota.setQuilometragemFinal(r.getDouble("quilometragem_final"));
                rota.setStatus(StatusRota.valueOf(r.getString("status")));
                rota.setPedidos(PedidoNaRotaDAO.getInstance().selectByRota(numero, pedidos));
                rota.setDespesas(DespesaDAO.getInstance().selectByRota(numero));
                return rota;
            });
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar as rotas.", e);
        }
    }
}
