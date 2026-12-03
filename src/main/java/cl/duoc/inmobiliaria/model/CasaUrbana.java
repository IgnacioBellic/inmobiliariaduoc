package cl.duoc.inmobiliaria.model;

public class CasaUrbana extends Propiedad {

    public static final String TIPO = "Casa Urbana";

    private int cantidadPisos;
    private String tipoEstacionamiento;

    public CasaUrbana(String codigo, String titulo, int habitaciones, int banos,
                      String gama, String estadoFisico, Propietario propietario,
                      int cantidadPisos, String tipoEstacionamiento) {
        super(codigo, titulo, habitaciones, banos, gama, estadoFisico, propietario);
        setCantidadPisos(cantidadPisos);
        setTipoEstacionamiento(tipoEstacionamiento);
    }

    public int getCantidadPisos() {
        return cantidadPisos;
    }

    public void setCantidadPisos(int cantidadPisos) {
        if (cantidadPisos < 1 || cantidadPisos > 4) {
            throw new IllegalArgumentException("Los pisos deben estar entre 1 y 4.");
        }
        this.cantidadPisos = cantidadPisos;
    }

    public String getTipoEstacionamiento() {
        return tipoEstacionamiento;
    }

    public void setTipoEstacionamiento(String tipoEstacionamiento) {
        if (tipoEstacionamiento == null || tipoEstacionamiento.equals("")) {
            throw new IllegalArgumentException("Selecciona el tipo de estacionamiento.");
        }
        this.tipoEstacionamiento = tipoEstacionamiento;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecioComercial() {
        double precio = calcularBaseComun();
        precio = precio + (cantidadPisos - 1) * 6000000;

        if (tipoEstacionamiento.equals("Descubierto")) {
            precio = precio + 3000000;
        } else if (tipoEstacionamiento.equals("Techado")) {
            precio = precio + 7000000;
        }

        return precio;
    }
}
