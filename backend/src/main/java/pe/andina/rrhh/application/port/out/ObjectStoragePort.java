package pe.andina.rrhh.application.port.out;

/**
 * Puerto de salida para almacenar archivos binarios (adjuntos de solicitudes).
 * Implementaciones: disco local o bucket AWS S3.
 */
public interface ObjectStoragePort {

    /** Identificador del proveedor guardado junto al adjunto (p. ej. {@code local} o {@code s3}). */
    String provider();

    /** Guarda el contenido bajo la clave indicada (sobrescribe si existe). */
    void put(String key, String contentType, byte[] content);

    /** Recupera el contenido de la clave; lanza {@code DomainException} si no existe. */
    byte[] get(String key);

    /** Elimina el objeto; no falla si ya no existe. */
    void delete(String key);
}
