package laboratorio.modelo;

/** Regra de quem é isento de multa (usada pelo Kit de componentes). */
public class IsencaoMulta implements RegraMulta {

    @Override
    public double calcularMulta(int diasAtraso) {
        return 0.0;
    }

    @Override
    public String descrever() {
        return "isento de multa";
    }
}
