package laboratorio.modelo;

/** Projetor: prazo de 2 dias. A regra de multa chega pelo construtor. */
public class Projetor extends Item {

    public static final String TIPO = "Projetor";
    private static final int PRAZO_DIAS = 2;

    public Projetor(String patrimonio, String descricao, RegraMulta regraMulta) {
        super(patrimonio, descricao, regraMulta);
    }

    @Override
    public int getPrazoDias() {
        return PRAZO_DIAS;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
