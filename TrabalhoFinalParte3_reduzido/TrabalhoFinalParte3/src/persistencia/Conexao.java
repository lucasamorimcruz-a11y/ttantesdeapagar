package persistencia;

import exceptions.SelectException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class Conexao {

    private static final String URL = "jdbc:postgresql://localhost:5432/transportadora";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "postgres";
    private static final String[] SCRIPTS = {"transportadora.sql", "../transportadora.sql"};

    private static Connection conexao;

    private Conexao() {
    }

    public interface Mapeador<T> {
        T mapear(ResultSet resultado) throws SQLException, SelectException;
    }

    public static Connection getConexao() throws SQLException {
        if (conexao == null || conexao.isClosed()) {
            try {
                Class.forName("org.postgresql.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver do PostgreSQL não encontrado.", e);
            }
            conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
        }
        return conexao;
    }

    // Cria as tabelas e sequences executando o script transportadora.sql (única definição do esquema).
    public static void criarTabelas() throws SQLException {
        String script = null;
        for (String arquivo : SCRIPTS) {
            if (Files.exists(Path.of(arquivo))) {
                try {
                    script = Files.readString(Path.of(arquivo));
                } catch (IOException e) {
                    throw new SQLException("Não foi possível ler o arquivo " + arquivo + ".", e);
                }
                break;
            }
        }
        if (script == null) {
            throw new SQLException("Arquivo transportadora.sql não encontrado (execute a partir da pasta do projeto).");
        }
        try (Statement comando = getConexao().createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    comando.execute(sql);
                }
            }
        }
    }

    public static int proximoValor(String sequencia) throws SQLException {
        try (Statement comando = getConexao().createStatement();
             ResultSet resultado = comando.executeQuery("select nextval('" + sequencia + "')")) {
            resultado.next();
            return resultado.getInt(1);
        }
    }

    // insert / update / delete com parâmetros posicionais (enums são gravados pelo name()).
    public static void executar(String sql, Object... parametros) throws SQLException {
        try (PreparedStatement comando = getConexao().prepareStatement(sql)) {
            preencher(comando, parametros);
            comando.executeUpdate();
        }
    }

    public static <T> ArrayList<T> consultar(String sql, Mapeador<T> mapeador, Object... parametros) throws SQLException, SelectException {
        ArrayList<T> lista = new ArrayList<>();
        try (PreparedStatement comando = getConexao().prepareStatement(sql)) {
            preencher(comando, parametros);
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapeador.mapear(resultado));
                }
            }
        }
        return lista;
    }

    public static <T> T consultarUm(String sql, Mapeador<T> mapeador, Object... parametros) throws SQLException, SelectException {
        ArrayList<T> lista = consultar(sql, mapeador, parametros);
        return lista.isEmpty() ? null : lista.get(0);
    }

    private static void preencher(PreparedStatement comando, Object[] parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object valor = parametros[i];
            if (valor instanceof Enum) {
                valor = ((Enum<?>) valor).name();
            }
            comando.setObject(i + 1, valor);
        }
    }

    public static void iniciarTransacao() throws SQLException {
        getConexao().setAutoCommit(false);
    }

    public static void confirmar() throws SQLException {
        getConexao().commit();
        getConexao().setAutoCommit(true);
    }

    public static void desfazer() {
        try {
            getConexao().rollback();
            getConexao().setAutoCommit(true);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
