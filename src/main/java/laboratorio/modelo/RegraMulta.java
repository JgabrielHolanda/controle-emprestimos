package laboratorio.modelo;

/**
 * Regra de cálculo da multa por atraso.
 *
 * É uma interface (e não uma classe abstrata) porque as três regras não
 * compartilham estado nem código: compartilham só o "contrato" de calcular
 * uma multa a partir dos dias de atraso. Qualquer classe pode cumprir esse
 * contrato, inclusive regras novas que surgirem depois.
 */
public interface RegraMulta {

    /** Calcula o valor total da multa para a quantidade de dias de atraso. */
    double calcularMulta(int diasAtraso);

    /** Texto curto que descreve a regra, para mostrar ao usuário. */
    String descrever();
}
