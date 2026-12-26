package laboratorio.modelo;

import java.time.LocalDate;

/**
 * O que é comum aos três tipos de item do acervo.
 *
 * É uma classe abstrata (e não uma interface) porque os tipos compartilham
 * ESTADO (patrimônio, descrição, situação, regra de multa) e CÓDIGO
 * (emprestar, devolver, calcular data prevista). Só o prazo e o nome do tipo
 * mudam, e por isso esses dois métodos são abstratos.
 */
public abstract class Item {

    private final String patrimonio;
    private String descricao;
    private final RegraMulta regraMulta;
    private boolean emprestado;

    protected Item(String patrimonio, String descricao, RegraMulta regraMulta) {
        if (patrimonio == null || patrimonio.isBlank()) {
            throw new IllegalArgumentException("O patrimonio do item e obrigatorio.");
        }
        if (regraMulta == null) {
            throw new IllegalArgumentException("Todo item precisa de uma regra de multa.");
        }
        this.patrimonio = patrimonio.trim();
        this.regraMulta = regraMulta;
        setDescricao(descricao);
        this.emprestado = false;
    }

    /** Prazo de empréstimo, em dias. Cada tipo de item define o seu. */
    public abstract int getPrazoDias();

    /** Nome do tipo, igual ao que aparece na primeira coluna do acervo.csv. */
    public abstract String getTipo();

    public String getPatrimonio() {
        return patrimonio;
    }

    public String getDescricao() {
        return descricao;
    }

    /**
     * A descrição pode ser corrigida; por isso tem setter, com validação dentro dele.
     * É final porque o construtor o chama: uma subclasse não pode trocar essa validação.
     */
    public final void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descricao do item e obrigatoria.");
        }
        if (descricao.contains(";")) {
            throw new IllegalArgumentException("A descricao nao pode conter ponto e virgula.");
        }
        this.descricao = descricao.trim();
    }

    public boolean estaEmprestado() {
        return emprestado;
    }

    public boolean estaDisponivel() {
        return !emprestado;
    }

    /** Marca o item como emprestado. Quem detecta o problema é quem lança a exceção. */
    public void emprestar() throws ItemJaEmprestadoException {
        if (emprestado) {
            throw new ItemJaEmprestadoException(this);
        }
        emprestado = true;
    }

    public void devolver() {
        if (!emprestado) {
            throw new IllegalStateException("O item " + patrimonio + " nao esta emprestado.");
        }
        emprestado = false;
    }

    /** Usa o prazo do tipo concreto sem perguntar qual é o tipo (polimorfismo). */
    public LocalDate calcularDataPrevista(LocalDate dataEmprestimo) {
        return dataEmprestimo.plusDays(getPrazoDias());
    }

    /** Delega para a regra de multa que o item recebeu no construtor. */
    public double calcularMulta(int diasAtraso) {
        return regraMulta.calcularMulta(diasAtraso);
    }

    public String descreverRegraMulta() {
        return regraMulta.descrever();
    }

    /** Linha gravada no acervo.csv, no formato tipo;patrimonio;descricao. */
    public String paraLinhaArquivo() {
        return getTipo() + ";" + patrimonio + ";" + descricao;
    }

    @Override
    public String toString() {
        String situacao = emprestado ? "emprestado" : "disponivel";
        return getTipo() + " " + patrimonio + " - " + descricao + " (" + situacao + ")";
    }
}
