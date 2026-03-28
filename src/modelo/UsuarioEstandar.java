package modelo;

/**
 * Subclase de {@link Usuario} con rol {@link Rol#ESTANDAR}.
 *
 * <p>Un usuario estándar solo puede operar sobre sí mismo: ver y editar su propio perfil.</p>
 */
public class UsuarioEstandar extends Usuario {

    /**
     * Crea un usuario con rol Estándar.
     *
     * @param nombreCompleto Nombre completo.
     * @param idUsuario      ID único.
     * @param username       Nombre de usuario para login.
     * @param contrasena     Contraseña.
     */
    public UsuarioEstandar(String nombreCompleto, String idUsuario,
                            String username, String contrasena) {
        super(nombreCompleto, idUsuario, username, contrasena, Rol.ESTANDAR);
    }

    /**
     * Un usuario estándar solo tiene permiso para operar sobre sí mismo.
     *
     * @param objetivo El usuario objetivo.
     * @return {@code true} solo si el objetivo es el mismo usuario.
     */
    @Override
    public boolean tienePermiso(Usuario objetivo) {
        return this.getIdUsuario().equals(objetivo.getIdUsuario());
    }
}
