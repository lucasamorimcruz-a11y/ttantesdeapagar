package persistencia;

import dados.TabelaPreco;
import dados.enums.Regiao;
import dados.enums.TipoDeServico;
import exceptions.InsertException;
import exceptions.SelectException;
import exceptions.UpdateException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

public class TabelaPrecoDAO {
    private static final String COLUNAS = "valor_kg, valor_km, valor_minimo, desconto_contratado, fator_economico, fator_expresso, fator_agendado, fator_local, fator_estadual, fator_interestadual, fator_outro";
    private static final String ATRIBUICOES = COLUNAS.replace(", ", " = ?, ") + " = ?";
    private static final TabelaPrecoDAO instance = new TabelaPrecoDAO();

    private TabelaPrecoDAO() {
    }

    public static TabelaPrecoDAO getInstance() {
        return instance;
    }

    public Integer insert(TabelaPreco t, boolean padrao) throws InsertException {
        if (t == null) {
            return null;
        }
        try {
            int id = Conexao.proximoValor("id_tabela_preco");
            Object[] valores = valores(t);
            Object[] parametros = Arrays.copyOf(valores, valores.length + 2);
            parametros[valores.length] = id;
            parametros[valores.length + 1] = padrao;
            Conexao.executar("insert into tabela_preco(" + COLUNAS + ", id, padrao) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", parametros);
            return id;
        } catch (SQLException e) {
            throw new InsertException("Erro ao inserir a tabela de preços.", e);
        }
    }

    public void updatePadrao(TabelaPreco t) throws UpdateException {
        try {
            Conexao.executar("update tabela_preco set " + ATRIBUICOES + " where padrao = true", valores(t));
        } catch (SQLException e) {
            throw new UpdateException("Erro ao atualizar a tabela de preços padrão.", e);
        }
    }

    public TabelaPreco select(Integer id) throws SelectException {
        if (id == null) {
            return null;
        }
        try {
            return Conexao.consultarUm("select * from tabela_preco where id = ?", this::montar, id);
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar a tabela de preços.", e);
        }
    }

    public TabelaPreco selectPadrao() throws SelectException {
        try {
            return Conexao.consultarUm("select * from tabela_preco where padrao = true", this::montar);
        } catch (SQLException e) {
            throw new SelectException("Erro ao buscar a tabela de preços padrão.", e);
        }
    }

    private Object[] valores(TabelaPreco t) {
        Map<TipoDeServico, Double> servico = t.getFatorPorTipoDeServico();
        Map<Regiao, Double> regiao = t.getFatorPorRegiao();
        return new Object[]{t.getValorPorKg(), t.getValorPorKm(), t.getValorMinimo(), t.getDescontoContratado(),
                servico.get(TipoDeServico.ECONOMICO), servico.get(TipoDeServico.EXPRESSO), servico.get(TipoDeServico.AGENDADO),
                regiao.get(Regiao.LOCAL), regiao.get(Regiao.ESTADUAL), regiao.get(Regiao.INTERESTADUAL), regiao.get(Regiao.OUTRO)};
    }

    private TabelaPreco montar(ResultSet r) throws SQLException {
        Map<TipoDeServico, Double> servico = new EnumMap<>(TipoDeServico.class);
        guardar(servico, TipoDeServico.ECONOMICO, r.getObject("fator_economico", Double.class));
        guardar(servico, TipoDeServico.EXPRESSO, r.getObject("fator_expresso", Double.class));
        guardar(servico, TipoDeServico.AGENDADO, r.getObject("fator_agendado", Double.class));
        Map<Regiao, Double> regiao = new EnumMap<>(Regiao.class);
        guardar(regiao, Regiao.LOCAL, r.getObject("fator_local", Double.class));
        guardar(regiao, Regiao.ESTADUAL, r.getObject("fator_estadual", Double.class));
        guardar(regiao, Regiao.INTERESTADUAL, r.getObject("fator_interestadual", Double.class));
        guardar(regiao, Regiao.OUTRO, r.getObject("fator_outro", Double.class));
        return new TabelaPreco(r.getDouble("valor_kg"), r.getDouble("valor_km"), r.getDouble("valor_minimo"),
                r.getDouble("desconto_contratado"), servico, regiao);
    }

    private <T> void guardar(Map<T, Double> mapa, T chave, Double valor) {
        if (valor != null) {
            mapa.put(chave, valor);
        }
    }
}
