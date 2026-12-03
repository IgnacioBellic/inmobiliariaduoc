package cl.duoc.inmobiliaria.model;

public class Parcela extends Propiedad {

    public static final String TIPO = "Parcela";

    private int superficieM2;
    private boolean tieneQuincho;

    public Parcela(String codigo, String titulo, int habitaciones, int banos,
                   String gama, String estadoFisico, Propietario propietario,
                   int superficieM2, boolean tieneQuincho) {
        super(codigo, titulo, habitaciones, banos, gama, estadoFisico, propietario);
        setSuperficieM2(superficieM2);
        this.tieneQuincho = tieneQuincho;
    }

    public int getSuperficieM2() {
        return superficieM2;
    }

    public void setSuperficieM2(int superficieM2) {
        if (superficieM2 < 500 || superficieM2 > 50000) {
            throw new IllegalArgumentException("La superficie debe estar entre 500 y 50000 m².");
        }
        this.superficieM2 = superficieM2;
    }

    public boolean isTieneQuincho() {
        return tieneQuincho;
    }

    public void setTieneQuincho(boolean tieneQuincho) {
        this.tieneQuincho = tieneQuincho;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioComercial() {
        double subtotal = calcularBaseComun();
        subtotal = subtotal + superficieM2 * 15000;

        if (tieneQuincho == true) {
            subtotal = subtotal + 8000000;
        }

        return subtotal * 1.10;
    }
}
