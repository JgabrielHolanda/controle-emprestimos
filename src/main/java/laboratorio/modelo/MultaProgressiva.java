package laboratorio.modelo;

/**
 * Multa que começa com um valor no primeiro dia e sobe um incremento a cada
 * dia seguinte (usada pelo Projetor: R$ 10, R$ 15, R$ 20, ...).
 */
public class MultaProgressiva implements RegraMulta {

    private final double valorPrimeiroDia;
    private final double incrementoDiario;

    public MultaProgressiva(double valorPrimeiroDia, double incrementoDiario) {
        if (valorPrimeiroDia <= 0) {
            throw new IllegalArgumentException("O valor do primeiro dia deve ser positivo.");
        }
        if (incrementoDiario < 0) {
            throw new IllegalArgumentException("O incremento diario nao pode ser negativo.");
        }
        this.valorPrimeiroDia = valorPrimeiroDia;
        this.incrementoDiario = incrementoDiario;
    }

    @Override
    public double calcularMulta(int diasAtraso) {
        double total = 0.0;
        double valorDoDia = valorPrimeiroDia;
        for (int dia = 1; dia <= diasAtraso; dia++) {
            total += valorDoDia;
            valorDoDia += incrementoDiario;
        }
        return total;
    }

    @Override
    public String descrever() {
        return String.format("R$ %.2f no primeiro dia, subindo R$ %.2f a cada dia seguinte",
                valorPrimeiroDia, incrementoDiario);
    }
}
