package cl.duoc.refugio.model;

public abstract class Mascota implements Seguible {

    private long id;
    private String codigo;
    private String nombre;

    public Mascota(long id, String codigo, String nombre) {
        this.id = id;
        setCodigo(codigo);
        setNombre(nombre);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        this.codigo = codigo.trim();
    }

    public abstract String getTipo_Mascota();
}


