package laboratorio.modelo;

/** Notebook: prazo de 7 dias. A regra de multa chega pelo construtor. */
public class Notebook extends Item {

    public static final String TIPO = "Notebook";
    private static final int PRAZO_DIAS = 7;

    public Notebook(String patrimonio, String descricao, RegraMulta regraMulta) {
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
