package model;


public abstract class Usuario {

    private int id;
    private String nome;
    private String cpf;
    private String email;
    private String senha;
    private String tipo;

    public Usuario() {
    }

    public Usuario(int id, String nome, String cpf, String email, String senha, String tipo) {
        this.id = id;
        this.tipo = tipo;

        setNome(nome);
        setCpf(cpf);
        setEmail(email);
        setSenha(senha);
    }

    public abstract int getDiasPrazoEmprestimo();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty())
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        this.nome = nome;
    }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) {
        if (cpf == null || cpf.length() != 11)
            throw new IllegalArgumentException("CPF deve ter 11 dígitos.");
        this.cpf = cpf;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("E-mail inválido.");
        this.email = email;
    }

    public String getSenha() { return senha; }
    public void setSenha(String senha) {
        if (senha == null || senha.isEmpty())
            throw new IllegalArgumentException("Senha não pode ser vazia.");
        this.senha = senha;
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return "[" + tipo + "] " + nome + " (CPF: " + cpf + ")";
    }
}
