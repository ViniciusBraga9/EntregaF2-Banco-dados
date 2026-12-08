package dao;

import conexao.Conexao;
import model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private final String usuario;
    private final String senha;

    public UsuarioDAO(String usuario, String senha) {
        this.usuario = usuario;
        this.senha = senha;
    }

    public void cadastrarCompleto(String nome, String cpf, String email, String senhaHash,
                                  String tipo, String logradouro, String bairro,
                                  String cidade, String uf) throws SQLException {
        String sql = "CALL sp_transacao_cadastro_completo(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.conectar(usuario, senha);
             CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, nome);
            cs.setString(2, cpf);
            cs.setString(3, email);
            cs.setString(4, senhaHash);
            cs.setString(5, tipo);
            cs.setString(6, logradouro);
            cs.setString(7, bairro);
            cs.setString(8, cidade);
            cs.setString(9, uf);
            cs.execute();
        }
    }

    public Usuario buscarPorEmail(String emailBusca) throws SQLException {
        String sql = "SELECT * FROM Usuarios WHERE email = ?";
        try (Connection con = Conexao.conectar(usuario, senha);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, emailBusca);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return montarUsuario(rs);
            }
        }
        return null;
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Usuarios WHERE id_usuario = ?";
        try (Connection con = Conexao.conectar(usuario, senha);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return montarUsuario(rs);
            }
        }
        return null;
    }

    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuarios";
        try (Connection con = Conexao.conectar(usuario, senha);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(montarUsuario(rs));
        }
        return lista;
    }

    private Usuario montarUsuario(ResultSet rs) throws SQLException {
        int id       = rs.getInt("id_usuario");
        String nome  = rs.getString("nome");
        String cpf   = rs.getString("cpf");
        String email = rs.getString("email");
        String senha = rs.getString("senha");
        String tipo  = rs.getString("tipo");

        if ("ALUNO".equals(tipo)) {
            return new Aluno(id, nome, cpf, email, senha);
        } else {
            return new Funcionario(id, nome, cpf, email, senha, tipo);
        }
    }
}