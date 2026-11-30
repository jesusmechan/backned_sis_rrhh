package pe.andina.rrhh.adapter.out.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.andina.rrhh.application.port.out.ObjectStoragePort;
import pe.andina.rrhh.domain.exception.DomainException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/**
 * Almacenamiento de adjuntos en un bucket AWS S3 (producción).
 */
public class S3ObjectStorageAdapter implements ObjectStoragePort {

    private static final Logger log = LoggerFactory.getLogger(S3ObjectStorageAdapter.class);

    private final S3Client s3;
    private final String bucket;

    public S3ObjectStorageAdapter(S3Client s3, String bucket) {
        this.s3 = s3;
        this.bucket = bucket;
    }

    @Override
    public String provider() {
        return "s3";
    }

    @Override
    public void put(String key, String contentType, byte[] content) {
        try {
            s3.putObject(PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .contentType(contentType)
                            .build(),
                    RequestBody.fromBytes(content));
        } catch (RuntimeException e) {
            log.error("No se pudo subir el adjunto a S3 key={}", key, e);
            throw DomainException.badRequest("No se pudo guardar el archivo");
        }
    }

    @Override
    public byte[] get(String key) {
        try {
            return s3.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(key).build())
                    .asByteArray();
        } catch (NoSuchKeyException e) {
            throw DomainException.notFound("Archivo no encontrado");
        }
    }

    @Override
    public void delete(String key) {
        try {
            s3.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (RuntimeException e) {
            log.warn("No se pudo eliminar el adjunto de S3 key={}", key, e);
        }
    }
}
