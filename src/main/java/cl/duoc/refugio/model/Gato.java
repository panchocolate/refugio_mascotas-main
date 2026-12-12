package cl.duoc.refugio.model;

import java.math.BigDecimal;

public class Gato extends Mascota {

    private BigDecimal pesoKg;

    public Gato(long id, String codigo, String nombre, BigDecimal pesoKg) {
        super(id, codigo, nombre);
        setPesoKg(pesoKg);
    }

    public BigDecimal getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(BigDecimal pesoKg) {
            if (pesoKg == null || pesoKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El peso debe ser un número positivo.");
        }
        this.pesoKg = pesoKg;
    }

    @Override
    public String getTipo_Mascota() {
        return "Gato";
    }

    @Override
    public String obtenerPlazoSeguimiento() {
        return "14 días";
    }

}
