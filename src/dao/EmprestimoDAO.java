package dao;

import conexao.Conexao;
import model.Emprestimo;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    private final String usuario;
    private final String senha;

    public EmprestimoDAO(String usuario, String senha) {
        this.usuario = usuario;
        this.senha = senha;
    }

    public void realizarEmprestimo(int idUsuario, int idLivro) throws SQLException {
        String sql = "CALL sp_transacao_emprestimo(?, ?)";
        try (Connection con = Conexao.conectar(usuario, senha);
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idUsuario);
            cs.setInt(2, idLivro);
            cs.execute();
        }
    }

    public void renovarEmprestimo(int idEmprestimo) throws SQLException {
        String sql = "CALL sp_renovar_emprestimo(?)";
        try (Connection con = Conexao.conectar(usuario, senha);
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idEmprestimo);
            cs.execute();
        }
    }

    public BigDecimal calcularMulta(int idEmprestimo) throws SQLException {
        String sql = "CALL sp_calcular_multa(?, ?)";
        try (Connection con = Conexao.conectar(usuario, senha);
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idEmprestimo);
            cs.registerOutParameter(2, Types.DECIMAL);
            cs.execute();
            return cs.getBigDecimal(2);
        }
    }

    public void realizarDevolucao(int idEmprestimo) throws SQLException {
        String sql = "UPDATE Emprestimos SET data_devolucao = NOW() WHERE id_emprestimo = ? AND data_devolucao IS NULL";
        try (Connection con = Conexao.conectar(usuario, senha);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEmprestimo);
            int linhas = ps.executeUpdate();
            if (linhas == 0) {
                throw new SQLException("Empréstimo não encontrado ou já devolvido.");
            }
            String upd = "UPDATE Livros SET quantidade_estoque = quantidade_estoque + 1 " +
                    "WHERE id_livro = (SELECT id_livro_fk FROM Emprestimos WHERE id_emprestimo = ?)";
            try (PreparedStatement ps2 = con.prepareStatement(upd)) {
                ps2.setInt(1, idEmprestimo);
                ps2.executeUpdate();
            }
        }
    }

    public List<Emprestimo> listarPorUsuario(int idUsuario) throws SQLException {
        List<Emprestimo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Emprestimos WHERE id_usuario_fk = ?";
        try (Connection con = Conexao.conectar(usuario, senha);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Emprestimo mapear(ResultSet rs) throws SQLException {
        return new Emprestimo(
                rs.getInt("id_emprestimo"),
                rs.getInt("id_usuario_fk"),
                rs.getInt("id_livro_fk"),
                rs.getTimestamp("data_saida") != null ? rs.getTimestamp("data_saida").toLocalDateTime() : null,
                rs.getDate("data_prevista") != null ? rs.getDate("data_prevista").toLocalDate() : null,
                rs.getTimestamp("data_devolucao") != null ? rs.getTimestamp("data_devolucao").toLocalDateTime() : null
        );
    }
}