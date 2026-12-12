package cl.duoc.refugio.app;

import cl.duoc.refugio.model.Mascota;
import cl.duoc.refugio.model.Gato;
import cl.duoc.refugio.model.Perro;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        List<Mascota> mascotas = new ArrayList<>();

        mascotas.add(new Perro(1L, "A-01", "Firulais", new BigDecimal("12.5")));
        mascotas.add(new Gato(2L, "B-02", "Mimi", new BigDecimal("4.2")));

        for (Mascota m : mascotas) {
            System.out.println(
                    m.getCodigo() + " | " +
                            m.getNombre() + " | " +
                            m.getTipo_Mascota() + " | " +
                            m.obtenerPlazoSeguimiento()
            );
        }
        try {
            Perro perroInvalido = new Perro(3L, "C-03", "Rex", new BigDecimal("-5"));
            mascotas.add(perroInvalido);
        } catch (IllegalArgumentException e) {
            System.out.println("Error capturado: " + e.getMessage());
        }

        Mascota encontrada1 = buscar(mascotas, "A-01");
        Mascota encontrada2 = buscar(mascotas, "B-02", "Gato");

        System.out.println("Búsqueda 1: " + (encontrada1 != null ? encontrada1.getNombre() : "No encontrada"));
        System.out.println("Búsqueda 2: " + (encontrada2 != null ? encontrada2.getNombre() : "No encontrada"));
    }

    public static Mascota buscar(List<Mascota> mascotas, String codigo) {
        for (Mascota m : mascotas) {
            if (m.getCodigo().equalsIgnoreCase(codigo)) {
                return m;
            }
        }
        return null;
    }

    //
    public static Mascota buscar(List<Mascota> mascotas, String codigo, String tipo) {
        for (Mascota m : mascotas) {
            if (m.getCodigo().equalsIgnoreCase(codigo) && m.getTipo_Mascota().equalsIgnoreCase(tipo)) {
                return m;
            }
        }
        return null;
    }
}