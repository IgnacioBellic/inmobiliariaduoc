package cl.duoc.inmobiliaria.model;

public abstract class Propiedad implements IComercializable {

    private String codigo;
    private String titulo;
    private int habitaciones;
    private int banos;
    private String gama;
    private String estadoFisico;
    private Propietario propietario;

    protected Propiedad(String codigo, String titulo, int habitaciones, int banos,
                        String gama, String estadoFisico, Propietario propietario) {
        setCodigo(codigo);
        setTitulo(titulo);
        setHabitaciones(habitaciones);
        setBanos(banos);
        setGama(gama);
        setEstadoFisico(estadoFisico);
        setPropietario(propietario);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.toUpperCase().matches("^VIV-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato VIV-0000.");
        }
        this.codigo = codigo.toUpperCase();
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.length() < 5 || titulo.length() > 60) {
            throw new IllegalArgumentException("El título debe tener entre 5 y 60 caracteres.");
        }
        this.titulo = titulo.trim();
    }

    public int getHabitaciones() {
        return habitaciones;
    }

    public void setHabitaciones(int habitaciones) {
        if (habitaciones < 1 || habitaciones > 15) {
            throw new IllegalArgumentException("Las habitaciones deben estar entre 1 y 15.");
        }
        this.habitaciones = habitaciones;
    }

    public int getBanos() {
        return banos;
    }

    public void setBanos(int banos) {
        if (banos < 1 || banos > 10) {
            throw new IllegalArgumentException("Los baños deben estar entre 1 y 10.");
        }
        this.banos = banos;
    }

    public String getGama() {
        return gama;
    }

    public void setGama(String gama) {
        if (gama == null || gama.equals("")) {
            throw new IllegalArgumentException("Selecciona la gama.");
        }
        this.gama = gama;
    }

    public String getEstadoFisico() {
        return estadoFisico;
    }

    public void setEstadoFisico(String estadoFisico) {
        if (estadoFisico == null || estadoFisico.equals("")) {
            throw new IllegalArgumentException("Selecciona el estado físico.");
        }
        this.estadoFisico = estadoFisico;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setPropietario(Propietario propietario) {
        if (propietario == null) {
            throw new IllegalArgumentException("Falta el propietario.");
        }
        this.propietario = propietario;
    }

    public abstract String getTipo();

    public abstract double calcularPrecioComercial();

    protected double calcularBaseComun() {
        double total = 0;

        if (gama.equals("Económica")) {
            total = 40000000;
        } else if (gama.equals("Media")) {
            total = 80000000;
        } else if (gama.equals("Alta")) {
            total = 140000000;
        } else if (gama.equals("Lujo")) {
            total = 250000000;
        }

        total = total + habitaciones * 8000000 + banos * 5000000;

        if (estadoFisico.equals("Para Remodelar")) {
            total = total - 12000000;
        } else if (estadoFisico.equals("En Reparación")) {
            total = total - 5000000;
        } else if (estadoFisico.equals("Como Nueva")) {
            total = total + 15000000;
        }

        return total;
    }

    @Override
    public double calcularComisionCorretaje() {
        return calcularPrecioComercial() * 0.02;
    }

    @Override
    public boolean verificarAptitudExhibicion() {
        if (estadoFisico.equals("Buen Estado") || estadoFisico.equals("Como Nueva")) {
            return true;
        }
        return false;
    }
}
