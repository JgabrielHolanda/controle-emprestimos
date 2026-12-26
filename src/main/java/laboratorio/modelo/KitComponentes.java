package laboratorio.modelo;

/** Kit de componentes: prazo de 15 dias. A regra de multa chega pelo construtor. */
public class KitComponentes extends Item {

    public static final String TIPO = "Kit de componentes";
    private static final int PRAZO_DIAS = 15;

    public KitComponentes(String patrimonio, String descricao, RegraMulta regraMulta) {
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
