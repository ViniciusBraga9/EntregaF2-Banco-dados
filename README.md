# 📚 LibraTech — Sistema de Gestão Bibliotecária
 
Projeto II — UNIFACISA  
Backend em Java 21 integrado com banco de dados MySQL.
 
---
 
## 🗂️ Estrutura do Projeto
 
```
src/
├── conexao/
│   └── Conexao.java          # Conexão JDBC com o banco
├── model/
│   ├── Usuario.java          # Superclasse abstrata
│   ├── Aluno.java            # Subclasse — prazo 7 dias
│   ├── Funcionario.java      # Subclasse — prazo 14 dias
│   ├── Livro.java            # Entidade Livro
│   ├── Emprestimo.java       # Entidade Empréstimo
│   └── Multa.java            # Entidade Multa
├── dao/
│   ├── LivroDAO.java         # Acesso a dados de Livros
│   ├── UsuarioDAO.java       # Acesso a dados de Usuários
│   ├── EmprestimoDAO.java    # Acesso a dados de Empréstimos
│   └── RelatorioDAO.java     # Consulta às Views do banco
└── Main.java                 # Ponto de entrada — interface JOptionPane
```
 
---
 
## 🛠️ Tecnologias Utilizadas
 
| Tecnologia | Versão |
|---|---|
| Java | 21 |
| MySQL | 8.0+ |
| JDBC Driver | MySQL Connector/J |
| IDE | IntelliJ IDEA |
| Banco (GUI) | DataGrip |
 
---
 
## ⚙️ Pré-requisitos
 
- Java 21 instalado
- MySQL 8.0 ou superior rodando localmente
- MySQL Connector/J adicionado ao projeto (`.jar`)
- Banco `db_libratech` criado via script SQL fornecido
 
---
 
## 🚀 Como Configurar e Rodar
 
### 1. Executar o Script SQL
 
Abra o DataGrip, conecte ao MySQL e execute o arquivo `script.sql`.  
Isso irá criar:
- Banco de dados `db_libratech`
- Todas as tabelas, views, stored procedures e triggers
- Os 4 usuários MySQL com suas permissões
 
### 2. Adicionar o Driver JDBC no IntelliJ
 
1. Baixe o **MySQL Connector/J** em: https://dev.mysql.com/downloads/connector/j/
2. No IntelliJ: `File` → `Project Structure` → `Libraries` → `+` → `Java`
3. Selecione o arquivo `mysql-connector-j-x.x.x.jar`
4. Clique OK
 
### 3. Configurar o Source Root
 
1. `File` → `Project Structure` → `Modules`
2. Clique na pasta `src` → botão **Sources**
3. Clique OK
 
### 4. Executar
 
Abra `Main.java` e clique no ▶ verde ao lado do `main`.
 
---
 
## 🔐 Usuários do Banco (Autenticação Real)
 
O login é feito **diretamente no MySQL** — não existe senha hardcoded no código Java.  
O próprio banco controla o que cada usuário pode fazer.
 
| Usuário MySQL | Perfil | Pode Excluir Livro? |
|---|---|---|
| `usr_gerente` | Funcionário | ✅ Sim |
| `usr_bibliotecario` | Funcionário | ✅ Sim |
| `usr_estagiario` | Funcionário | ❌ Acesso Negado |
| `usr_aluno` | Aluno | — (menu diferente) |
 
---
 
## 🖥️ Fluxo da Aplicação
 
```
Iniciar
   │
   ▼
[Selecionar Perfil]
   Funcionário / Aluno / Sair
   │
   ▼
[Login MySQL]
   Usuário + Senha → testa conexão real
   │
   ├── ALUNO ──────────────────────────────────┐
   │                                           │
   │   • Consultar Acervo (sem preço)          │
   │   • Meus Empréstimos                      │
   │   • Sair                                  │
   │                                           │
   └── FUNCIONÁRIO ───────────────────────────┐│
                                              ││
       • Cadastrar Livro                      ││
       • Realizar Empréstimo                  ││
       • Renovar Empréstimo                   ││
       • Realizar Devolução (calcula multa)   ││
       • Excluir Livro *                      ││
       • Relatórios                           ││
       • Cadastrar Usuário                    ││
       • Sair                                 ││
```
 
> \* O `usr_estagiario` que tentar excluir um livro receberá a mensagem  
> **"ERRO: Acesso Negado!"** — bloqueio feito pelo banco, capturado via `SQLException`.
 
---
 
## 🧱 Conceitos de POO Aplicados
 
### Encapsulamento
Todos os atributos das classes `model` são `private`, acessados apenas via getters e setters com validação:
```java
public void setNome(String nome) {
    if (nome == null || nome.trim().isEmpty())
        throw new IllegalArgumentException("Nome não pode ser vazio.");
    this.nome = nome;
}
```
 
### Herança
`Aluno` e `Funcionario` estendem a superclasse abstrata `Usuario`:
```
Usuario (abstract)
├── Aluno
└── Funcionario
```
 
### Polimorfismo
O método `getDiasPrazoEmprestimo()` é sobrescrito em cada subclasse:
```java
// Aluno
public int getDiasPrazoEmprestimo() { return 7; }
 
// Funcionario
public int getDiasPrazoEmprestimo() { return 14; }
```
 
---
 
## 🗄️ Recursos do Banco Utilizados
 
| Recurso | Nome | Usado em |
|---|---|---|
| View | `vw_acervo_publico` | `LivroDAO.listarAcervoPublico()` |
| View | `vw_livros_atrasados` | `RelatorioDAO.livrosAtrasados()` |
| View | `vw_ranking_leitura` | `RelatorioDAO.rankingLeitura()` |
| View | `vw_dashboard_financeiro` | `RelatorioDAO.dashboardFinanceiro()` |
| Procedure | `sp_transacao_emprestimo` | `EmprestimoDAO.realizarEmprestimo()` |
| Procedure | `sp_renovar_emprestimo` | `EmprestimoDAO.renovarEmprestimo()` |
| Procedure | `sp_calcular_multa` | `EmprestimoDAO.calcularMulta()` |
| Procedure | `sp_transacao_cadastro_completo` | `UsuarioDAO.cadastrarCompleto()` |
 
---
 
## 🏛️ Padrão DAO
 
Cada entidade possui sua classe DAO responsável por toda comunicação com o banco:
 
```java
// Exemplo — LivroDAO recebe as credenciais no construtor
LivroDAO livroDAO = new LivroDAO(dbUser, dbSenha);
livroDAO.cadastrar(livro);
```
 
As credenciais são passadas em tempo de execução (digitadas pelo usuário), nunca fixas no código.
 
---
 
## ⚠️ A Armadilha do Estagiário
 
Um dos requisitos do projeto demonstra **segurança por permissões de banco**:
 
```java
// O Java tenta excluir normalmente
livroDAO.excluir(idLivro); // ← banco REJEITA para usr_estagiario
 
// O catch captura o erro de permissão
} catch (SQLException e) {
    JOptionPane.showMessageDialog(null,
        "ERRO: Acesso Negado!\n...",
        "Acesso Negado", JOptionPane.ERROR_MESSAGE);
}
```
 
O controle de acesso está no banco (GRANT/REVOKE), não no Java — demonstrando o princípio do menor privilégio.
 
