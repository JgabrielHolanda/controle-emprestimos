package laboratorio.modelo;

/**
 * Estudante ou servidor autorizado a pegar itens emprestados.
 * Matrícula e nome não mudam depois do cadastro, por isso não há setters.
 */
public class Pessoa {

    private final String matricula;
    private final String nome;

    public Pessoa(String matricula, String nome) {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("A matricula e obrigatoria.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome e obrigatorio.");
        }
        this.matricula = matricula.trim();
        this.nome = nome.trim();
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return nome + " (" + matricula + ")";
    }
}
