package model;

import java.math.BigDecimal;

public class Multa {

    private int id;
    private int idEmprestimo;
    private BigDecimal valor;
    private boolean pago;

    public Multa() {}

    public Multa(int id, int idEmprestimo, BigDecimal valor, boolean pago) {
        this.id = id;
        this.idEmprestimo = idEmprestimo;
        setValor(valor);
        this.pago = pago;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdEmprestimo() { return idEmprestimo; }
    public void setIdEmprestimo(int idEmprestimo) { this.idEmprestimo = idEmprestimo; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Valor da multa não pode ser negativo.");
        this.valor = valor;
    }

    public boolean isPago() { return pago; }
    public void setPago(boolean pago) { this.pago = pago; }

    @Override
    public String toString() {
        return "[ID:" + id + "] Empréstimo:" + idEmprestimo +
                " | Valor: R$ " + valor +
                " | " + (pago ? "PAGO" : "PENDENTE");
    }
}