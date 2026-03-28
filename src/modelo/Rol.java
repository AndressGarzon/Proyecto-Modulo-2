package modelo;

/**
 * Enum que representa los roles disponibles en el sistema.
 * Cada rol determina qué operaciones puede realizar un usuario.
 */
public enum Rol {

    /** Tiene acceso total: crear, eliminar y modificar cualquier usuario. */
    ADMINISTRADOR,

    /** Solo puede ver y modificar su propio perfil. */
    ESTANDAR
}
