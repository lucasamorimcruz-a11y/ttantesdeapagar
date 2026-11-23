package persistencia;

import dados.Cliente;
import dados.Endereco;
import dados.Pessoa;
import dados.PessoaFisica;
import dados.PessoaJuridica;
import dados.enums.TipoCliente;
import exceptions.InsertException;
import exceptions.SelectException;

import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteDAO {
    private static final ClienteDAO instance = new ClienteDAO();

    private ClienteDAO() {
    }

    public static ClienteDAO getInstance() {
        return instance;
    }

    public void insert(Cliente c) throws InsertException {
        Pessoa p = c.getPessoa();
        Integer idEndereco = EnderecoDAO.getInstance().insert(p.getEndereco());
        Integer idTabela = TabelaPrecoDAO.getInstance().insert(c.getTabelaDePreco(), false);
        String tipoPessoa = "FISICA";
        String razaoSocial = null;
        String inscricaoEstadual = null;
        if (p instanceof PessoaJuridica) {
            PessoaJuridica juridica = (PessoaJuridica) p;
            tipoPessoa = "JURIDICA";
            razaoSocial = juridica.getRazaoSocial();
            inscricaoEstadual = juridica.getInscricaoEstadual();
        }
        try {
            Conexao.executar("insert into cliente(documento, tipo_pessoa, nome, telefone, email, razao_social, inscricao_estadual, id_endereco, tipo_cliente, id_tabela_preco, limite_credito) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    p.getDocumento(), tipoPessoa, p.getNome(), p.getTelefone(), p.getEmail(), razaoSocial, inscricaoEstadual,
                    idEndereco, c.getTipoCliente(), idTabela, c.getLimiteDeCredito());
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir o cliente.", e);
        }
    }

    public ArrayList<Cliente> selectAll() throws SelectException {
        try {
            return Conexao.consultar("select * from cliente order by nome", r -> {
                String nome = r.getString("nome");
                String telefone = r.getString("telefone");
                String email = r.getString("email");
                String documento = r.getString("documento");
                Endereco endereco = EnderecoDAO.getInstance().select(r.getObject("id_endereco", Integer.class));
                Pessoa pessoa;
                if (r.getString("tipo_pessoa").equals("JURIDICA")) {
                    pessoa = new PessoaJuridica(nome, endereco, telefone, email, documento,
                            r.getString("razao_social"), r.getString("inscricao_estadual"));
                } else {
                    pessoa = new PessoaFisica(nome, endereco, telefone, email, documento);
                }
                return new Cliente(pessoa, TipoCliente.valueOf(r.getString("tipo_cliente")),
                        TabelaPrecoDAO.getInstance().select(r.getObject("id_tabela_preco", Integer.class)),
                        r.getDouble("limite_credito"));
            });
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar os clientes.", e);
        }
    }
}
