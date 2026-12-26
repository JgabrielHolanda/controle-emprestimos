package laboratorio.modelo;

/** Multa de valor fixo por dia de atraso (usada pelo Notebook: R$ 5,00 por dia). */
public class MultaFixaPorDia implements RegraMulta {

    private final double valorPorDia;

    public MultaFixaPorDia(double valorPorDia) {
        if (valorPorDia <= 0) {
            throw new IllegalArgumentException("O valor por dia da multa deve ser positivo.");
        }
        this.valorPorDia = valorPorDia;
    }

    @Override
    public double calcularMulta(int diasAtraso) {
        if (diasAtraso <= 0) {
            return 0.0;
        }
        return diasAtraso * valorPorDia;
    }

    @Override
    public String descrever() {
        return String.format("R$ %.2f por dia de atraso", valorPorDia);
    }
}
