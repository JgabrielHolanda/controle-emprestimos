package laboratorio.modelo;

/**
 * Exceção de regra de negócio: tentativa de emprestar um item que já está
 * emprestado. É verificada (extends Exception) para obrigar quem chama a
 * tratar o caso.
 */
public class ItemJaEmprestadoException extends Exception {

    private static final long serialVersionUID = 1L;

    public ItemJaEmprestadoException(Item item) {
        super("O item " + item.getPatrimonio() + " (" + item.getDescricao()
                + ") ja esta emprestado e nao pode ser emprestado de novo.");
    }
}
