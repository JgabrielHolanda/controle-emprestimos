package laboratorio.persistencia;

/**
 * Problema ao ler ou gravar um arquivo da pasta dados (arquivo inexistente,
 * sem permissão etc.). Guarda a causa original para não perder a informação.
 */
public class ArquivoDadosException extends Exception {

    private static final long serialVersionUID = 1L;

    public ArquivoDadosException(String mensagem) {
        super(mensagem);
    }

    public ArquivoDadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
