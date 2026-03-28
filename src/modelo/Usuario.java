package modelo;

/**
 * Clase base que representa a un usuario del sistema.
 * Encapsula información personal, credenciales, rol e historial de acciones.
 *
 * <p>Utiliza herencia: {@link Administrador} y {@link UsuarioEstandar} extienden esta clase.</p>
 */
public abstract class Usuario {

    // ── Atributos ────────────────────────────────────────────────────────────

    private String nombreCompleto;
    private final String idUsuario;      // inmutable: no cambia nunca
    private final String username;       // inmutable: usado para iniciar sesión
    private String contrasena;
    private Rol rol;
    private boolean cuentaBloqueada;
    private int intentosFallidos;

    /** Historial de acciones del usuario (máximo 100 entradas). */
    private final AccionHistorial[] historial;
    private int totalAcciones;

    private static final int MAX_ACCIONES = 100;
    private static final int MAX_INTENTOS = 3;

    // ── Constructor ──────────────────────────────────────────────────────────

    /**
     * Crea un nuevo usuario con todos sus datos.
     *
     * @param nombreCompleto Nombre completo del usuario.
     * @param idUsuario      ID único del usuario.
     * @param username       Nombre de usuario para iniciar sesión (único).
     * @param contrasena     Contraseña del usuario.
     * @param rol            Rol asignado ({@link Rol#ADMINISTRADOR} o {@link Rol#ESTANDAR}).
     */
    public Usuario(String nombreCompleto, String idUsuario, String username,
                   String contrasena, Rol rol) {
        this.nombreCompleto = nombreCompleto;
        this.idUsuario = idUsuario;
        this.username = username;
        this.contrasena = contrasena;
        this.rol = rol;
        this.historial = new AccionHistorial[MAX_ACCIONES];
        this.totalAcciones = 0;
        this.cuentaBloqueada = false;
        this.intentosFallidos = 0;
    }

    // ── Método abstracto de permisos ─────────────────────────────────────────

    /**
     * Indica si este usuario puede operar sobre otro usuario.
     * La lógica varía según el rol (polimorfismo).
     *
     * @param objetivo El usuario sobre el que se desea operar.
     * @return {@code true} si tiene permiso; {@code false} en caso contrario.
     */
    public abstract boolean tienePermiso(Usuario objetivo);

    // ── Historial ────────────────────────────────────────────────────────────

    /**
     * Registra una nueva acción en el historial de este usuario.
     * Si el historial está lleno (100 entradas), la acción más antigua se descarta.
     *
     * @param descripcion Texto que describe la acción realizada.
     */
    public void registrarAccion(String descripcion) {
        if (totalAcciones < MAX_ACCIONES) {
            historial[totalAcciones] = new AccionHistorial(descripcion);
            totalAcciones++;
        } else {
            // Desplazar: eliminar la más antigua (índice 0) y agregar al final
            System.arraycopy(historial, 1, historial, 0, MAX_ACCIONES - 1);
            historial[MAX_ACCIONES - 1] = new AccionHistorial(descripcion);
        }
    }

    /**
     * Muestra en consola el historial completo de acciones del usuario.
     */
    public void mostrarHistorial() {
        if (totalAcciones == 0) {
            System.out.println("  (sin acciones registradas)");
            return;
        }
        for (int i = 0; i < totalAcciones; i++) {
            System.out.println("  " + (i + 1) + ". " + historial[i]);
        }
    }

    // ── Inicio de sesión ─────────────────────────────────────────────────────

    /**
     * Valida la contraseña y gestiona el contador de intentos fallidos.
     * Bloquea la cuenta tras {@value #MAX_INTENTOS} intentos fallidos consecutivos.
     *
     * @param contrasenaIngresada Contraseña proporcionada por el usuario.
     * @return {@code true} si la contraseña es correcta y la cuenta no está bloqueada.
     */
    public boolean validarContrasena(String contrasenaIngresada) {
        if (cuentaBloqueada) return false;

        if (this.contrasena.equals(contrasenaIngresada)) {
            intentosFallidos = 0;
            return true;
        }

        intentosFallidos++;
        if (intentosFallidos >= MAX_INTENTOS) {
            cuentaBloqueada = true;
        }
        return false;
    }

    // ── Getters y Setters ────────────────────────────────────────────────────

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getIdUsuario() { return idUsuario; }

    public String getUsername() { return username; }

    /**
     * Actualiza la contraseña si la contraseña actual proporcionada es correcta.
     *
     * @param contrasenaActual   Contraseña actual para validación.
     * @param nuevaContrasena    Nueva contraseña a establecer.
     * @return {@code true} si se actualizó; {@code false} si la validación falló.
     */
    public boolean setContrasena(String contrasenaActual, String nuevaContrasena) {
        if (!this.contrasena.equals(contrasenaActual)) return false;
        this.contrasena = nuevaContrasena;
        return true;
    }

    /**
     * Actualiza la contraseña directamente (uso exclusivo de administradores).
     *
     * @param nuevaContrasena Nueva contraseña.
     */
    public void setContrasenaDirect(String nuevaContrasena) {
        this.contrasena = nuevaContrasena;
    }

    public Rol getRol() { return rol; }

    public void setRol(Rol rol) { this.rol = rol; }

    public boolean isCuentaBloqueada() { return cuentaBloqueada; }

    /**
     * Desbloquea la cuenta y resetea el contador de intentos fallidos.
     * Solo debe llamarse desde un administrador.
     */
    public void desbloquearCuenta() {
        this.cuentaBloqueada = false;
        this.intentosFallidos = 0;
    }

    public int getIntentоsFallidos() { return intentosFallidos; }

    // ── toString ──

    @Override
    public String toString() {
        return String.format("Usuario{id='%s', username='%s', nombre='%s', rol=%s, bloqueado=%s}",
                idUsuario, username, nombreCompleto, rol, cuentaBloqueada);
    }
}
