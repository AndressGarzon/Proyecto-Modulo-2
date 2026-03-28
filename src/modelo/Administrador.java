package modelo;

/**
 * Subclase de {@link Usuario} con rol {@link Rol#ADMINISTRADOR}.
 *
 * <p>Un administrador tiene permiso para operar sobre cualquier usuario del sistema,
 * incluyendo otros administradores.</p>
 */
public class Administrador extends Usuario {

    /**
     * Crea un usuario con rol Administrador.
     *
     * @param nombreCompleto Nombre completo.
     * @param idUsuario      ID único.
     * @param username       Nombre de usuario para login.
     * @param contrasena     Contraseña.
     */
    public Administrador(String nombreCompleto, String idUsuario,
                         String username, String contrasena) {
        super(nombreCompleto, idUsuario, username, contrasena, Rol.ADMINISTRADOR);
    }

    /**
     * Un administrador tiene permiso para operar sobre cualquier usuario.
     *
     * @param objetivo El usuario objetivo (no importa quién sea).
     * @return Siempre {@code true}.
     */
    @Override
    public boolean tienePermiso(Usuario objetivo) {
        return true;
    }

    /**
     * Cambia el rol de otro usuario en tiempo de ejecución.
     *
     * @param objetivo  El usuario al que se le cambiará el rol.
     * @param nuevoRol  El nuevo rol a asignar.
     */
    public void cambiarRol(Usuario objetivo, Rol nuevoRol) {
        objetivo.setRol(nuevoRol);
    }
}
