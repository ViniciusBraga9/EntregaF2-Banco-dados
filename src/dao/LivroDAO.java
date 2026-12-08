package dao;

import conexao.Conexao;
import model.Livro;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    private final String usuario;
    private final String senha;

    public LivroDAO(String usuario, String senha) {
        this.usuario = usuario;
        this.senha = senha;
    }

    public void cadastrar(Livro livro) throws SQLException {
        String sql = "INSERT INTO Livros (titulo, autor, isbn, preco_custo, quantidade_estoque, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexao.conectar(usuario, senha);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, livro.getTitulo());
            ps.setString(2, livro.getAutor());
            ps.setString(3, livro.getIsbn());
            ps.setBigDecimal(4, livro.getPrecoCusto());
            ps.setInt(5, livro.getQuantidadeEstoque());
            ps.setString(6, livro.getStatus());
            ps.executeUpdate();
        }
    }

    public List<Livro> listarAcervoPublico() throws SQLException {
        List<Livro> lista = new ArrayList<>();
        String sql = "SELECT id_livro, titulo, autor, isbn, quantidade_estoque, status FROM vw_acervo_publico";
        try (Connection con = Conexao.conectar(usuario, senha);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Livro l = new Livro();
                l.setId(rs.getInt("id_livro"));
                l.setTitulo(rs.getString("titulo"));
                l.setAutor(rs.getString("autor"));
                l.setIsbn(rs.getString("isbn"));
                l.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
                l.setStatus(rs.getString("status"));
                lista.add(l);
            }
        }
        return lista;
    }

    public void excluir(int idLivro) throws SQLException {
        String sql = "DELETE FROM Livros WHERE id_livro = ?";
        try (Connection con = Conexao.conectar(usuario, senha);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLivro);
            ps.executeUpdate();
        }
    }

    public Livro buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Livros WHERE id_livro = ?";
        try (Connection con = Conexao.conectar(usuario, senha);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Livro(
                            rs.getInt("id_livro"),
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getString("isbn"),
                            rs.getBigDecimal("preco_custo"),
                            rs.getInt("quantidade_estoque"),
                            rs.getString("status")
                    );
                }
            }
        }
        return null;
    }
}