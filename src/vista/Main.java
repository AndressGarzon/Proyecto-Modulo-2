package vista;

import modelo.Rol;
import modelo.Usuario;
import servicio.SistemaGestion;

import java.util.Scanner;

/**
 * Interfaz de consola interactiva del sistema de gestión de clientes.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final SistemaGestion sistema = new SistemaGestion();

    public static void main(String[] args) {
        sistema.inicializarDatosPrueba();

        System.out.println("-------------------------------------------");
        System.out.println("    SISTEMA DE GESTIÓN DE CLIENTES         ");
        System.out.println("-------------------------------------------");
        System.out.println("  Usuarios de prueba:");
        System.out.println("    Admin : carlos / admin123");
        System.out.println("    Normal: ana / ana2024");
        System.out.println("    Normal: pedro / pedro2024");

        boolean ejecutando = true;
        while (ejecutando) {
            System.out.println("\n┌─────────────────────────┐");
            System.out.println("│  1. Iniciar sesión      │");
            System.out.println("│  0. Salir               │");
            System.out.println("└─────────────────────────┘");
            System.out.print("  Opción: ");
            String opcion = sc.nextLine().trim();

            switch (opcion) {
                case "1" -> menuSesion();
                case "0" -> { System.out.println("  ¡Hasta luego!"); ejecutando = false; }
                default  -> System.out.println("  Opción no válida.");
            }
        }
    }

    // ── Login ───

    private static void menuSesion() {
        System.out.println("\n── Inicio de sesión ──");
        System.out.print("  Username  : ");
        String username = sc.nextLine().trim();
        System.out.print("  Contraseña: ");
        String pass = sc.nextLine().trim();

        Usuario sesion = sistema.iniciarSesion(username, pass);
        if (sesion == null) return;

        if (sesion.getRol() == Rol.ADMINISTRADOR) {
            menuAdministrador(sesion);
        } else {
            menuEstandar(sesion);
        }
    }

    // ── Menú Administrador ──

    private static void menuAdministrador(Usuario sesion) {
        boolean activo = true;
        while (activo) {
            System.out.println("\n╔══════════════════════════════════════════╗");
            System.out.printf( "║  ADMIN: %-32s ║%n", sesion.getUsername());
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  GESTIÓN DE USUARIOS                    ║");
            System.out.println("║   1.  Listar todos los usuarios         ║");
            System.out.println("║   2.  Buscar por ID                     ║");
            System.out.println("║   3.  Buscar por username               ║");
            System.out.println("║   4.  Buscar por nombre (parcial)       ║");
            System.out.println("║   5.  Filtrar por rol                   ║");
            System.out.println("║   6.  Crear nuevo usuario               ║");
            System.out.println("║   7.  Actualizar nombre de usuario      ║");
            System.out.println("║   8.  Actualizar contraseña de usuario  ║");
            System.out.println("║   9.  Eliminar usuario                  ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  ROLES Y SEGURIDAD                      ║");
            System.out.println("║   10. Cambiar rol de usuario            ║");
            System.out.println("║   11. Desbloquear cuenta                ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  HISTORIAL                              ║");
            System.out.println("║   12. Ver historial de un usuario       ║");
            System.out.println("║   13. Ver mi historial                  ║");
            System.out.println("║   14. Auditoría global                  ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║   0.  Cerrar sesión                     ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print("  Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1"  -> sistema.listarTodos(sesion);
                case "2"  -> {
                    System.out.print("  ID a buscar: ");
                    Usuario u = sistema.buscarPorId(sc.nextLine().trim());
                    System.out.println(u != null ? "  → " + u : "  No encontrado.");
                }
                case "3"  -> {
                    System.out.print("  Username a buscar: ");
                    Usuario u = sistema.buscarPorUsername(sc.nextLine().trim());
                    System.out.println(u != null ? "  → " + u : "  No encontrado.");
                }
                case "4"  -> {
                    System.out.print("  Texto en nombre: ");
                    sistema.buscarPorNombreParcial(sesion, sc.nextLine().trim());
                }
                case "5"  -> {
                    System.out.print("  Rol (ADMINISTRADOR / ESTANDAR): ");
                    try { sistema.listarPorRol(sesion, Rol.valueOf(sc.nextLine().trim().toUpperCase())); }
                    catch (IllegalArgumentException e) { System.out.println("  Rol no válido."); }
                }
                case "6"  -> crearUsuario(sesion);
                case "7"  -> {
                    System.out.print("  ID del usuario: ");
                    String id = sc.nextLine().trim();
                    System.out.print("  Nuevo nombre completo: ");
                    sistema.actualizarNombre(sesion, id, sc.nextLine().trim());
                }
                case "8"  -> {
                    System.out.print("  ID del usuario: ");
                    String id = sc.nextLine().trim();
                    System.out.print("  Nueva contraseña: ");
                    sistema.actualizarContrasena(sesion, id, null, sc.nextLine().trim());
                }
                case "9"  -> {
                    System.out.print("  ID del usuario a eliminar: ");
                    String id = sc.nextLine().trim();
                    System.out.print("  ¿Confirmar eliminación? (s/n): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("s")) sistema.eliminarUsuario(sesion, id);
                    else System.out.println("  Cancelado.");
                }
                case "10" -> {
                    System.out.print("  ID del usuario: ");
                    String id = sc.nextLine().trim();
                    System.out.print("  Nuevo rol (ADMINISTRADOR / ESTANDAR): ");
                    try { sistema.cambiarRol(sesion, id, Rol.valueOf(sc.nextLine().trim().toUpperCase())); }
                    catch (IllegalArgumentException e) { System.out.println("  Rol no válido."); }
                }
                case "11" -> {
                    System.out.print("  ID del usuario a desbloquear: ");
                    sistema.desbloquearCuenta(sesion, sc.nextLine().trim());
                }
                case "12" -> {
                    System.out.print("  ID del usuario: ");
                    sistema.verHistorial(sesion, sc.nextLine().trim());
                }
                case "13" -> sistema.verHistorial(sesion, sesion.getIdUsuario());
                case "14" -> sistema.auditoriaGlobal(sesion);
                case "0"  -> {
                    sesion.registrarAccion("Cerró sesión.");
                    System.out.println("  Sesión cerrada. ¡Hasta luego!");
                    activo = false;
                }
                default -> System.out.println("  Opción no válida.");
            }
        }
    }

    // Menu Estandar

    private static void menuEstandar(Usuario sesion) {
        boolean activo = true;
        while (activo) {
            System.out.println("\n╔══════════════════════════════════════════╗");
            System.out.printf( "║  USUARIO: %-31s ║%n", sesion.getUsername());
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║   1. Ver mi perfil                      ║");
            System.out.println("║   2. Actualizar mi nombre               ║");
            System.out.println("║   3. Cambiar mi contraseña              ║");
            System.out.println("║   4. Ver mi historial de acciones       ║");
            System.out.println("║   0. Cerrar sesión                      ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print("  Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1" -> System.out.println("  " + sesion);
                case "2" -> {
                    System.out.print("  Nuevo nombre completo: ");
                    sistema.actualizarNombre(sesion, sesion.getIdUsuario(), sc.nextLine().trim());
                }
                case "3" -> {
                    System.out.print("  Contraseña actual: ");
                    String actual = sc.nextLine().trim();
                    System.out.print("  Nueva contraseña: ");
                    sistema.actualizarContrasena(sesion, sesion.getIdUsuario(), actual, sc.nextLine().trim());
                }
                case "4" -> sistema.verHistorial(sesion, sesion.getIdUsuario());
                case "0" -> {
                    sesion.registrarAccion("Cerró sesión.");
                    System.out.println("  Sesión cerrada. ¡Hasta luego!");
                    activo = false;
                }
                default -> System.out.println("  Opción no válida.");
            }
        }
    }

    // ── Helper: crear usuario ─────────────────────────────────────────────────

    private static void crearUsuario(Usuario sesion) {
        System.out.println("  ── Crear nuevo usuario ──");
        System.out.print("  ID único     : ");
        String id = sc.nextLine().trim();
        System.out.print("  Nombre       : ");
        String nombre = sc.nextLine().trim();
        System.out.print("  Username     : ");
        String username = sc.nextLine().trim();
        System.out.print("  Contraseña   : ");
        String pass = sc.nextLine().trim();
        System.out.print("  Rol (ADMINISTRADOR / ESTANDAR): ");
        Rol rol;
        try {
            rol = Rol.valueOf(sc.nextLine().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("  Rol no reconocido. Se usará ESTANDAR.");
            rol = Rol.ESTANDAR;
        }
        sistema.crearUsuario(sesion, nombre, id, username, pass, rol);
    }
}
