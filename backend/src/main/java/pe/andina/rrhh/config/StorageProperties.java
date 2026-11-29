package pe.andina.rrhh.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración de almacenamiento de adjuntos.
 * provider=local → carpeta en disco; provider=s3 → bucket AWS.
 */
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    /** local | s3 */
    private String provider = "local";
    private String bucket = "";
    private String region = "us-east-1";
    private String keyPrefix = "rrhh";
    private String localRoot = "./uploads";
    /** Endpoint opcional (LocalStack / MinIO). Vacío = AWS real. */
    private String endpoint = "";
    private boolean pathStyleAccess = false;
    /** Si quedan vacíos se usa perfil (~/.aws) o la cadena por defecto de AWS. */
    private String accessKey = "";
    private String secretKey = "";
    /** Perfil de AWS CLI (p. ej. java-s3). Tiene prioridad si no hay access/secret. */
    private String profile = "";

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getKeyPrefix() {
        return keyPrefix;
    }

    public void setKeyPrefix(String keyPrefix) {
        this.keyPrefix = keyPrefix;
    }

    public String getLocalRoot() {
        return localRoot;
    }

    public void setLocalRoot(String localRoot) {
        this.localRoot = localRoot;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public boolean isPathStyleAccess() {
        return pathStyleAccess;
    }

    public void setPathStyleAccess(boolean pathStyleAccess) {
        this.pathStyleAccess = pathStyleAccess;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public boolean isS3() {
        return "s3".equalsIgnoreCase(provider);
    }
}
