package persistencia;

import dados.Motorista;
import dados.enums.Situacao;
import dados.enums.TipoDeVeiculo;
import dados.enums.TipoDeVinculo;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class MotoristaDAO {
    private static final MotoristaDAO instance = new MotoristaDAO();

    private MotoristaDAO() {
    }

    public static MotoristaDAO getInstance() {
        return instance;
    }

    public void insert(Motorista m) throws InsertException {
        Integer idEndereco = EnderecoDAO.getInstance().insert(m.getEndereco());
        try {
            Conexao.executar("insert into motorista(cpf, nome, telefone, email, id_endereco, cnh_numero, cnh_categoria, cnh_validade, data_admissao, vinculo, situacao) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    m.getCPF(), m.getNome(), m.getTelefone(), m.getEmail(), idEndereco, m.getCnhNumero(), m.getCnhCategoria(),
                    m.getCnhValidade(), m.getDataDeAdmissao(), m.getVinculo(), m.getSituacao());
            for (TipoDeVeiculo tipo : m.getTipoDeVeiculosDisponiveis()) {
                Conexao.executar("insert into motorista_tipo_veiculo(cpf, tipo) values (?, ?)", m.getCPF(), tipo);
            }
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir o motorista.", e);
        }
    }

    public ArrayList<Motorista> selectAll() throws SelectException {
        try {
            return Conexao.consultar("select * from motorista order by nome", r -> {
                String cpf = r.getString("cpf");
                ArrayList<TipoDeVeiculo> tipos = Conexao.consultar("select tipo from motorista_tipo_veiculo where cpf = ?",
                        t -> TipoDeVeiculo.valueOf(t.getString("tipo")), cpf);
                return new Motorista(r.getString("nome"), EnderecoDAO.getInstance().select(r.getObject("id_endereco", Integer.class)),
                        r.getString("telefone"), r.getString("email"), cpf, r.getString("cnh_numero"),
                        r.getString("cnh_categoria"), r.getObject("cnh_validade", LocalDate.class),
                        r.getObject("data_admissao", LocalDate.class), TipoDeVinculo.valueOf(r.getString("vinculo")),
                        Situacao.valueOf(r.getString("situacao")), tipos);
            });
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar os motoristas.", e);
        }
    }
}
