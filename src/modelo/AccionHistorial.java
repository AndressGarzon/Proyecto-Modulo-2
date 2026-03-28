package modelo;

/**
 * Representa una acción registrada en el historial de un usuario.
 * Cada acción tiene una descripción y una marca de tiempo.
 */
public class AccionHistorial {

    private final String descripcion;
    private final long timestamp;

    /**
     * Crea una nueva acción con la descripción dada y la hora actual.
     *
     * @param descripcion Texto que describe la acción realizada.
     */
    public AccionHistorial(String descripcion) {
        this.descripcion = descripcion;
        this.timestamp = System.currentTimeMillis();
    }

    /** @return La descripción de la acción. */
    public String getDescripcion() {
        return descripcion;
    }

    /** @return El timestamp en milisegundos de cuando ocurrió la acción. */
    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + descripcion;
    }
}
