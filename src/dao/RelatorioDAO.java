package dao;

import conexao.Conexao;

import java.sql.*;

public class RelatorioDAO {

    private final String usuario;
    private final String senha;

    public RelatorioDAO(String usuario, String senha) {
        this.usuario = usuario;
        this.senha = senha;
    }

    public String livrosAtrasados() throws SQLException {
        String sql = "SELECT * FROM vw_livros_atrasados";
        StringBuilder sb = new StringBuilder("=== LIVROS ATRASADOS ===\n");
        try (Connection con = Conexao.conectar(usuario, senha);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int count = 0;
            while (rs.next()) {
                count++;
                sb.append("Usuário: ").append(rs.getString("nome_usuario"))
                        .append(" | Livro: ").append(rs.getString("titulo_livro"))
                        .append(" | Atraso: ").append(rs.getInt("dias_atraso")).append(" dia(s)\n");
            }
            if (count == 0) sb.append("Nenhum empréstimo atrasado.\n");
        }
        return sb.toString();
    }

    public String rankingLeitura() throws SQLException {
        String sql = "SELECT * FROM vw_ranking_leitura";
        StringBuilder sb = new StringBuilder("=== TOP 10 MAIS LIDOS ===\n");
        try (Connection con = Conexao.conectar(usuario, senha);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int pos = 1;
            while (rs.next()) {
                sb.append(pos++).append(". ")
                        .append(rs.getString("titulo"))
                        .append(" — ").append(rs.getString("autor"))
                        .append(" (").append(rs.getInt("total_emprestimos")).append(" empréstimos)\n");
            }
        }
        return sb.toString();
    }

    public String dashboardFinanceiro() throws SQLException {
        String sql = "SELECT * FROM vw_dashboard_financeiro";
        StringBuilder sb = new StringBuilder("=== DASHBOARD FINANCEIRO ===\n");
        try (Connection con = Conexao.conectar(usuario, senha);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                sb.append("Total de multas: ").append(rs.getInt("total_multas")).append("\n")
                        .append("Valor total: R$ ").append(rs.getBigDecimal("valor_total_multas")).append("\n")
                        .append("Arrecadado: R$ ").append(rs.getBigDecimal("valor_arrecadado")).append("\n")
                        .append("Pendente: R$ ").append(rs.getBigDecimal("valor_pendente")).append("\n");
            }
        }
        return sb.toString();
    }
}