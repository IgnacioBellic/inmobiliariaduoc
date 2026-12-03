package cl.duoc.inmobiliaria.model;

public class Propietario {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Propietario(String rut, String nombreCompleto, String telefono, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().equals("")) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        String aux = rut.trim().replace(".", "").toUpperCase();
        if (!aux.matches("^\\d{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("El RUT debe tener formato 12345678-9.");
        }
        this.rut = aux;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.length() < 5 || nombreCompleto.length() > 80) {
            throw new IllegalArgumentException("El nombre debe tener entre 5 y 80 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos.");
        }
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.equals("")) {
            throw new IllegalArgumentException("El correo no puede estar vacío.");
        }
        String aux = correo.trim();
        if (!aux.contains("@") || aux.startsWith("@") || aux.endsWith("@")) {
            throw new IllegalArgumentException("El correo debe tener un @ válido.");
        }
        this.correo = aux;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
