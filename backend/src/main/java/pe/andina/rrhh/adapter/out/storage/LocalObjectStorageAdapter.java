package pe.andina.rrhh.adapter.out.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.andina.rrhh.application.port.out.ObjectStoragePort;
import pe.andina.rrhh.domain.exception.DomainException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Almacenamiento en disco local (desarrollo). Las claves se resuelven dentro de una carpeta raíz.
 */
public class LocalObjectStorageAdapter implements ObjectStoragePort {

    private static final Logger log = LoggerFactory.getLogger(LocalObjectStorageAdapter.class);

    private final Path root;

    public LocalObjectStorageAdapter(Path root) {
        this.root = root.toAbsolutePath().normalize();
    }

    @Override
    public String provider() {
        return "local";
    }

    @Override
    public void put(String key, String contentType, byte[] content) {
        Path destino = resolver(key);
        try {
            Files.createDirectories(destino.getParent());
            Files.write(destino, content);
        } catch (IOException e) {
            log.error("No se pudo guardar el adjunto local key={}", key, e);
            throw DomainException.badRequest("No se pudo guardar el archivo");
        }
    }

    @Override
    public byte[] get(String key) {
        Path origen = resolver(key);
        try {
            return Files.readAllBytes(origen);
        } catch (IOException e) {
            throw DomainException.notFound("Archivo no encontrado");
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolver(key));
        } catch (IOException e) {
            log.warn("No se pudo eliminar el adjunto local key={}", key, e);
        }
    }

    /** Evita path traversal: el destino debe quedar dentro de la raíz. */
    private Path resolver(String key) {
        Path p = root.resolve(key).normalize();
        if (!p.startsWith(root)) {
            throw DomainException.badRequest("Clave de archivo inválida");
        }
        return p;
    }
}
