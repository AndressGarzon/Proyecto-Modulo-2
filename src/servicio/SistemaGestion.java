package servicio;

import modelo.Administrador;
import modelo.Rol;
import modelo.Usuario;
import modelo.UsuarioEstandar;

/**
 * Servicio central del sistema de gestión de clientes.
 *
 * <p>Mantiene el registro de usuarios en un array de tamaño fijo y aplica
 * las reglas de permisos antes de ejecutar cualquier operación.</p>
 */
public class SistemaGestion {

    private static final int MAX_USUARIOS = 50;

    private final Usuario[] usuarios;
    private int totalUsuarios;

    public SistemaGestion() {
        this.usuarios = new Usuario[MAX_USUARIOS];
        this.totalUsuarios = 0;
    }

    // ── Datos de prueba ───────────────────────────────────────────────────────

    /**
     * Carga usuarios de prueba al iniciar la aplicación.
     */
    public void inicializarDatosPrueba() {
        usuarios[totalUsuarios++] = new Administrador("Carlos Admin", "U001", "carlos",  "admin123");
        usuarios[totalUsuarios++] = new UsuarioEstandar("Ana López",   "U002", "ana",    "ana2024");
        usuarios[totalUsuarios++] = new UsuarioEstandar("Pedro García","U003", "pedro",  "pedro2024");
        System.out.println("  [Sistema] Datos de prueba cargados. (" + totalUsuarios + " usuarios)");
    }

    // ── Crear usuario ─────────────────────────────────────────────────────────

    public boolean crearUsuario(Usuario solicitante, String nombreCompleto, String idNuevo,
                                String usernamNuevo, String contrasena, Rol rol) {
        if (solicitante.isCuentaBloqueada()) {
            System.out.println("  ✗ Tu cuenta está bloqueada."); return false;
        }
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Solo administradores pueden crear usuarios.");
            solicitante.registrarAccion("Intento sin permiso: crear usuario " + idNuevo);
            return false;
        }
        if (totalUsuarios >= MAX_USUARIOS) {
            System.out.println("  ✗ Sistema lleno."); return false;
        }
        if (buscarPorId(idNuevo) != null) {
            System.out.println("  ✗ Ya existe un usuario con ID: " + idNuevo); return false;
        }
        if (buscarPorUsername(usernamNuevo) != null) {
            System.out.println("  ✗ Ya existe el username: " + usernamNuevo); return false;
        }

        Usuario nuevo = (rol == Rol.ADMINISTRADOR)
                ? new Administrador(nombreCompleto, idNuevo, usernamNuevo, contrasena)
                : new UsuarioEstandar(nombreCompleto, idNuevo, usernamNuevo, contrasena);

        usuarios[totalUsuarios++] = nuevo;
        solicitante.registrarAccion("Creó usuario: " + idNuevo + " (" + usernamNuevo + ")");
        System.out.println("  ✓ Usuario creado: " + nuevo);
        return true;
    }

    // ── Buscar usuario ────────────────────────────────────────────────────────

    public Usuario buscarPorId(String idUsuario) {
        for (int i = 0; i < totalUsuarios; i++)
            if (usuarios[i].getIdUsuario().equals(idUsuario)) return usuarios[i];
        return null;
    }

    public Usuario buscarPorUsername(String username) {
        for (int i = 0; i < totalUsuarios; i++)
            if (usuarios[i].getUsername().equalsIgnoreCase(username)) return usuarios[i];
        return null;
    }

    public void buscarPorNombreParcial(Usuario solicitante, String texto) {
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Sin permiso."); return;
        }
        boolean encontrado = false;
        System.out.println("  Resultados para \"" + texto + "\":");
        for (int i = 0; i < totalUsuarios; i++) {
            if (usuarios[i].getNombreCompleto().toLowerCase().contains(texto.toLowerCase())) {
                System.out.println("    → " + usuarios[i]);
                encontrado = true;
            }
        }
        if (!encontrado) System.out.println("    (ningún resultado)");
        solicitante.registrarAccion("Búsqueda por nombre: " + texto);
    }

    public void listarPorRol(Usuario solicitante, Rol rol) {
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Sin permiso."); return;
        }
        boolean encontrado = false;
        System.out.println("  Usuarios con rol " + rol + ":");
        for (int i = 0; i < totalUsuarios; i++) {
            if (usuarios[i].getRol() == rol) {
                System.out.println("    → " + usuarios[i]);
                encontrado = true;
            }
        }
        if (!encontrado) System.out.println("    (ninguno)");
    }

    // ── Actualizar usuario ────────────────────────────────────────────────────

    public boolean actualizarNombre(Usuario solicitante, String idObjetivo, String nuevoNombre) {
        if (solicitante.isCuentaBloqueada()) { System.out.println("  ✗ Tu cuenta está bloqueada."); return false; }
        Usuario objetivo = buscarPorId(idObjetivo);
        if (objetivo == null) { System.out.println("  ✗ Usuario no encontrado: " + idObjetivo); return false; }
        if (!solicitante.tienePermiso(objetivo)) {
            System.out.println("  ✗ Sin permiso para modificar a: " + idObjetivo);
            solicitante.registrarAccion("Intento sin permiso: cambiar nombre de " + idObjetivo);
            return false;
        }
        String anterior = objetivo.getNombreCompleto();
        objetivo.setNombreCompleto(nuevoNombre);
        solicitante.registrarAccion("Actualizó nombre de " + idObjetivo + ": \"" + anterior + "\" → \"" + nuevoNombre + "\"");
        objetivo.registrarAccion("Nombre actualizado a: " + nuevoNombre);
        System.out.println("  ✓ Nombre actualizado correctamente.");
        return true;
    }

    public boolean actualizarContrasena(Usuario solicitante, String idObjetivo,
                                         String contrasenaActual, String nuevaContrasena) {
        if (solicitante.isCuentaBloqueada()) { System.out.println("  ✗ Tu cuenta está bloqueada."); return false; }
        Usuario objetivo = buscarPorId(idObjetivo);
        if (objetivo == null) { System.out.println("  ✗ Usuario no encontrado: " + idObjetivo); return false; }
        if (!solicitante.tienePermiso(objetivo)) {
            System.out.println("  ✗ Sin permiso para modificar a: " + idObjetivo);
            return false;
        }
        // Admin puede cambiar sin conocer la contraseña actual
        if (solicitante.getRol() == Rol.ADMINISTRADOR) {
            objetivo.setContrasenaDirect(nuevaContrasena);
        } else {
            if (!objetivo.setContrasena(contrasenaActual, nuevaContrasena)) {
                System.out.println("  ✗ Contraseña actual incorrecta."); return false;
            }
        }
        solicitante.registrarAccion("Actualizó contraseña de: " + idObjetivo);
        objetivo.registrarAccion("Su contraseña fue actualizada.");
        System.out.println("  ✓ Contraseña actualizada correctamente.");
        return true;
    }

    // ── Eliminar usuario ──────────────────────────────────────────────────────

    public boolean eliminarUsuario(Usuario solicitante, String idObjetivo) {
        if (solicitante.isCuentaBloqueada()) { System.out.println("  ✗ Tu cuenta está bloqueada."); return false; }
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Solo administradores pueden eliminar usuarios.");
            return false;
        }
        if (solicitante.getIdUsuario().equals(idObjetivo)) {
            System.out.println("  ✗ No puedes eliminar tu propia cuenta."); return false;
        }
        int indice = -1;
        for (int i = 0; i < totalUsuarios; i++) {
            if (usuarios[i].getIdUsuario().equals(idObjetivo)) { indice = i; break; }
        }
        if (indice == -1) { System.out.println("  ✗ Usuario no encontrado: " + idObjetivo); return false; }

        String usernameEliminado = usuarios[indice].getUsername();
        System.arraycopy(usuarios, indice + 1, usuarios, indice, totalUsuarios - indice - 1);
        usuarios[--totalUsuarios] = null;
        solicitante.registrarAccion("Eliminó usuario: " + idObjetivo + " (" + usernameEliminado + ")");
        System.out.println("  ✓ Usuario eliminado: " + idObjetivo + " (" + usernameEliminado + ")");
        return true;
    }

    // ── Inicio de sesión ──────────────────────────────────────────────────────

    public Usuario iniciarSesion(String username, String contrasena) {
        Usuario usuario = buscarPorUsername(username);
        if (usuario == null) { System.out.println("  ✗ Usuario no encontrado."); return null; }
        if (usuario.isCuentaBloqueada()) {
            System.out.println("  ✗ Cuenta bloqueada. Contacta a un administrador."); return null;
        }
        if (usuario.validarContrasena(contrasena)) {
            usuario.registrarAccion("Inició sesión.");
            System.out.println("  ✓ Bienvenido/a, " + usuario.getNombreCompleto() + " [" + usuario.getRol() + "]");
            return usuario;
        } else {
            if (usuario.isCuentaBloqueada()) {
                System.out.println("  ✗ Contraseña incorrecta. Cuenta BLOQUEADA por demasiados intentos.");
            } else {
                System.out.println("  ✗ Contraseña incorrecta. Intento " + usuario.getIntentоsFallidos() + "/3.");
            }
            return null;
        }
    }

    // ── Historial ─────────────────────────────────────────────────────────────

    public void verHistorial(Usuario solicitante, String idObjetivo) {
        Usuario objetivo = buscarPorId(idObjetivo);
        if (objetivo == null) { System.out.println("  ✗ Usuario no encontrado: " + idObjetivo); return; }
        if (!solicitante.tienePermiso(objetivo)) {
            System.out.println("  ✗ Sin permiso para ver el historial de: " + idObjetivo); return;
        }
        System.out.println("  Historial de " + objetivo.getUsername() + ":");
        objetivo.mostrarHistorial();
        if (!solicitante.getIdUsuario().equals(idObjetivo))
            solicitante.registrarAccion("Consultó historial de: " + idObjetivo);
    }

    public void auditoriaGlobal(Usuario solicitante) {
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Solo administradores pueden ver la auditoría global."); return;
        }
        System.out.println("  ══ Auditoría global — todos los usuarios ══");
        for (int i = 0; i < totalUsuarios; i++) {
            System.out.println("  ── " + usuarios[i].getUsername() + " [" + usuarios[i].getRol() + "] ──");
            usuarios[i].mostrarHistorial();
        }
        solicitante.registrarAccion("Realizó auditoría global.");
    }

    // ── Desbloquear cuenta ────────────────────────────────────────────────────

    public boolean desbloquearCuenta(Usuario solicitante, String idObjetivo) {
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Solo administradores pueden desbloquear cuentas."); return false;
        }
        Usuario objetivo = buscarPorId(idObjetivo);
        if (objetivo == null) { System.out.println("  ✗ Usuario no encontrado: " + idObjetivo); return false; }
        if (!objetivo.isCuentaBloqueada()) {
            System.out.println("  La cuenta de " + idObjetivo + " no está bloqueada."); return false;
        }
        objetivo.desbloquearCuenta();
        solicitante.registrarAccion("Desbloqueó cuenta de: " + idObjetivo);
        objetivo.registrarAccion("Cuenta desbloqueada por administrador.");
        System.out.println("  ✓ Cuenta desbloqueada: " + idObjetivo);
        return true;
    }

    // ── Cambiar rol ───────────────────────────────────────────────────────────

    public boolean cambiarRol(Usuario solicitante, String idObjetivo, Rol nuevoRol) {
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Solo administradores pueden cambiar roles."); return false;
        }
        Usuario objetivo = buscarPorId(idObjetivo);
        if (objetivo == null) { System.out.println("  ✗ Usuario no encontrado: " + idObjetivo); return false; }
        Rol anterior = objetivo.getRol();
        objetivo.setRol(nuevoRol);
        solicitante.registrarAccion("Cambió rol de " + idObjetivo + ": " + anterior + " → " + nuevoRol);
        objetivo.registrarAccion("Rol cambiado a: " + nuevoRol);
        System.out.println("  ✓ Rol actualizado: " + anterior + " → " + nuevoRol);
        return true;
    }

    // ── Listar todos ──────────────────────────────────────────────────────────

    public void listarTodos(Usuario solicitante) {
        if (solicitante.getRol() != Rol.ADMINISTRADOR) {
            System.out.println("  ✗ Sin permiso."); return;
        }
        System.out.println("  ══ Usuarios registrados (" + totalUsuarios + "/" + MAX_USUARIOS + ") ══");
        for (int i = 0; i < totalUsuarios; i++)
            System.out.println("  " + (i + 1) + ". " + usuarios[i]);
    }
}
