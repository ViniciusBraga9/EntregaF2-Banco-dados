import dao.*;
import model.*;

import javax.swing.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class Main {

    private static String dbUser;
    private static String dbSenha;

    public static void main(String[] args) {

        String[] perfis = {"Funcionário", "Aluno", "Sair"};
        int perfil = JOptionPane.showOptionDialog(
                null,
                "Qual é o seu perfil de acesso?",
                "LibraTech — Acesso ao Sistema",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                perfis,
                perfis[0]
        );

        if (perfil == 2 || perfil == JOptionPane.CLOSED_OPTION) {
            System.exit(0);
        }

        // O perfil define quais usuários do banco aparecem
        if (perfil == 1) {
            dbUser = "usr_aluno";
        } else {
            String[] funcionarios = {"usr_gerente", "usr_bibliotecario", "usr_estagiario"};
            dbUser = (String) JOptionPane.showInputDialog(null,
                    "Selecione seu usuário:",
                    "Login — Funcionário", JOptionPane.QUESTION_MESSAGE,
                    null, funcionarios, funcionarios[0]);

            if (dbUser == null) {
                System.exit(0);
            }
        }

        JPasswordField senhaField = new JPasswordField(20);
        int confirmaSenha = JOptionPane.showConfirmDialog(
                null, senhaField, "Senha de " + dbUser + ":",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (confirmaSenha != JOptionPane.OK_OPTION) {
            System.exit(0);
        }
        dbSenha = new String(senhaField.getPassword());

        try {
            conexao.Conexao.conectar(dbUser, dbSenha).close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Falha na autenticação!\n" + e.getMessage(),
                    "Erro de Login", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        JOptionPane.showMessageDialog(null,
                "Bem-vindo, " + dbUser + "!\nConexão estabelecida com sucesso.",
                "LibraTech", JOptionPane.INFORMATION_MESSAGE);

        if (perfil == 1) {
            menuAluno();
        } else {
            menuFuncionario();
        }
    }
    private static void menuAluno() {
        LivroDAO livroDAO = new LivroDAO(dbUser, dbSenha);
        EmprestimoDAO empDAO = new EmprestimoDAO(dbUser, dbSenha);

        String[] opcoes = {"Consultar Acervo Disponível", "Meus Empréstimos", "Sair"};

        int opcao;
        do {
            opcao = JOptionPane.showOptionDialog(
                    null, "O que deseja fazer?", "Menu — Aluno",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opcoes, opcoes[0]);

            switch (opcao) {
                case 0:
                    try {
                        List<Livro> acervo = livroDAO.listarAcervoPublico();
                        if (acervo.isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Nenhum livro disponível no acervo.");
                        } else {
                            StringBuilder sb = new StringBuilder("=== ACERVO DISPONÍVEL ===\n\n");
                            for (Livro l : acervo) sb.append(l).append("\n");
                            JOptionPane.showMessageDialog(null, sb.toString(), "Acervo", JOptionPane.INFORMATION_MESSAGE);
                        }
                    } catch (SQLException e) {
                        mostrarErro(e);
                    }
                    break;

                case 1:
                    String idStr = JOptionPane.showInputDialog("Digite seu ID de usuário:");
                    if (idStr != null) {
                        try {
                            int idUsu = Integer.parseInt(idStr.trim());
                            List<Emprestimo> lista = empDAO.listarPorUsuario(idUsu);
                            if (lista.isEmpty()) {
                                JOptionPane.showMessageDialog(null, "Nenhum empréstimo encontrado.");
                            } else {
                                StringBuilder sb = new StringBuilder("=== MEUS EMPRÉSTIMOS ===\n\n");
                                for (Emprestimo e : lista) sb.append(e).append("\n");
                                JOptionPane.showMessageDialog(null, sb.toString());
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(null, "ID inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
                        } catch (SQLException e) {
                            mostrarErro(e);
                        }
                    }
                    break;
            }
        } while (opcao != 2 && opcao != JOptionPane.CLOSED_OPTION);

        JOptionPane.showMessageDialog(null, "Até logo!", "LibraTech", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void menuFuncionario() {
        LivroDAO livroDAO    = new LivroDAO(dbUser, dbSenha);
        EmprestimoDAO empDAO = new EmprestimoDAO(dbUser, dbSenha);
        UsuarioDAO usuDAO    = new UsuarioDAO(dbUser, dbSenha);
        RelatorioDAO relDAO  = new RelatorioDAO(dbUser, dbSenha);

        String[] opcoes = {
                "1. Cadastrar Livro",
                "2. Realizar Empréstimo",
                "3. Renovar Empréstimo",
                "4. Realizar Devolução",
                "5. Excluir Livro",
                "6. Relatórios",
                "7. Cadastrar Usuário",
                "8. Sair"
        };

        int opcao;
        do {
            opcao = JOptionPane.showOptionDialog(
                    null, "Selecione uma operação:", "Menu — Funcionário",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opcoes, opcoes[0]);

            switch (opcao) {
                case 0:
                    try {
                        String titulo   = JOptionPane.showInputDialog("Título:");
                        String autor    = JOptionPane.showInputDialog("Autor:");
                        String isbn     = JOptionPane.showInputDialog("ISBN:");
                        String precoStr = JOptionPane.showInputDialog("Preço de custo (ex: 29.90):");
                        String qtdStr   = JOptionPane.showInputDialog("Quantidade em estoque:");

                        Livro l = new Livro();
                        l.setTitulo(titulo);
                        l.setAutor(autor);
                        l.setIsbn(isbn);
                        l.setPrecoCusto(new BigDecimal(precoStr.replace(",",".")));
                        l.setQuantidadeEstoque(Integer.parseInt(qtdStr));
                        l.setStatus("DISPONIVEL");

                        livroDAO.cadastrar(l);
                        JOptionPane.showMessageDialog(null, "Livro cadastrado com sucesso!");
                    } catch (IllegalArgumentException ex) {
                        JOptionPane.showMessageDialog(null, "Dado inválido: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                    } catch (SQLException e) {
                        mostrarErro(e);
                    }
                    break;

                case 1:
                    try {
                        String uId = JOptionPane.showInputDialog("ID do Usuário:");
                        String lId = JOptionPane.showInputDialog("ID do Livro:");
                        empDAO.realizarEmprestimo(Integer.parseInt(uId), Integer.parseInt(lId));
                        JOptionPane.showMessageDialog(null, "Empréstimo realizado com sucesso!");
                    } catch (SQLException e) {
                        mostrarErro(e);
                    }
                    break;

                case 2:
                    try {
                        String eId = JOptionPane.showInputDialog("ID do Empréstimo:");
                        empDAO.renovarEmprestimo(Integer.parseInt(eId));
                        JOptionPane.showMessageDialog(null, "Empréstimo renovado por mais 7 dias!");
                    } catch (SQLException e) {
                        mostrarErro(e);
                    }
                    break;

                case 3:
                    try {
                        String devId = JOptionPane.showInputDialog("ID do Empréstimo:");
                        int idEmp = Integer.parseInt(devId);
                        BigDecimal multa = empDAO.calcularMulta(idEmp);
                        String msg = multa.compareTo(BigDecimal.ZERO) > 0
                                ? "Multa por atraso: R$ " + multa + "\nDeseja confirmar a devolução?"
                                : "Devolução no prazo. Confirmar?";
                        int conf = JOptionPane.showConfirmDialog(null, msg, "Devolução", JOptionPane.YES_NO_OPTION);
                        if (conf == JOptionPane.YES_OPTION) {
                            empDAO.realizarDevolucao(idEmp);
                            JOptionPane.showMessageDialog(null, "Devolução registrada com sucesso!");
                        }
                    } catch (SQLException e) {
                        mostrarErro(e);
                    }
                    break;

                case 4: // ARMADILHA DO ESTAGIÁRIO
                    try {
                        String delId = JOptionPane.showInputDialog("ID do Livro a excluir:");
                        int conf = JOptionPane.showConfirmDialog(null,
                                "Tem certeza? Esta ação acionará o log de auditoria.",
                                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
                        if (conf == JOptionPane.YES_OPTION) {
                            livroDAO.excluir(Integer.parseInt(delId));
                            JOptionPane.showMessageDialog(null, "Livro excluído. Registro salvo no log de auditoria.");
                        }
                    } catch (SQLException e) {
                        int c = e.getErrorCode();
                        if (c == 1142 || c == 1143 || c == 1370 || c == 1044) {
                            JOptionPane.showMessageDialog(null,
                                    "ERRO: Acesso Negado!\nSeu perfil de usuário não tem permissão para excluir registros do sistema.",
                                    "Acesso Negado", JOptionPane.ERROR_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(null,
                                    "Erro ao excluir (código " + c + "):\n" + e.getMessage(),
                                    "Erro", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                    break;

                case 5:
                    String[] relOpcoes = {"Livros Atrasados", "Ranking de Leitura", "Dashboard Financeiro", "Voltar"};
                    int rel = JOptionPane.showOptionDialog(null, "Escolha o relatório:",
                            "Relatórios", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                            null, relOpcoes, relOpcoes[0]);
                    try {
                        switch (rel) {
                            case 0: JOptionPane.showMessageDialog(null, relDAO.livrosAtrasados()); break;
                            case 1: JOptionPane.showMessageDialog(null, relDAO.rankingLeitura()); break;
                            case 2: JOptionPane.showMessageDialog(null, relDAO.dashboardFinanceiro()); break;
                        }
                    } catch (SQLException e) {
                        mostrarErro(e);
                    }
                    break;

                case 6:
                    try {
                        String nome  = JOptionPane.showInputDialog("Nome completo:");
                        String cpf   = JOptionPane.showInputDialog("CPF (11 dígitos, sem pontos):");
                        String email = JOptionPane.showInputDialog("E-mail:");
                        String hash  = JOptionPane.showInputDialog("Senha:");
                        String[] tipos = {"ALUNO","GERENTE","BIBLIOTECARIO","ESTAGIARIO"};
                        String tipo = (String) JOptionPane.showInputDialog(null, "Tipo de usuário:",
                                "Tipo", JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]);
                        String log = JOptionPane.showInputDialog("Logradouro:");
                        String bai = JOptionPane.showInputDialog("Bairro:");
                        String cid = JOptionPane.showInputDialog("Cidade:");
                        String uf  = JOptionPane.showInputDialog("UF (2 letras):");

                        usuDAO.cadastrarCompleto(nome, cpf, email, hash, tipo, log, bai, cid, uf);
                        JOptionPane.showMessageDialog(null, "Usuário cadastrado com sucesso!");
                    } catch (SQLException e) {
                        mostrarErro(e);
                    }
                    break;
            }
        } while (opcao != 7 && opcao != JOptionPane.CLOSED_OPTION);

        JOptionPane.showMessageDialog(null, "Sessão encerrada. Até logo!", "LibraTech", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void mostrarErro(SQLException e) {
        String msg = e.getMessage().contains("denied") || e.getErrorCode() == 1142
                ? "ERRO: Acesso Negado!\nSeu perfil de usuário não tem permissão para esta operação."
                : "Erro no banco de dados:\n" + e.getMessage();
        JOptionPane.showMessageDialog(null, msg, "Erro", JOptionPane.ERROR_MESSAGE);
    }
}