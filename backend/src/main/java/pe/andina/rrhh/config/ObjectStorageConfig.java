package pe.andina.rrhh.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.andina.rrhh.adapter.out.storage.LocalObjectStorageAdapter;
import pe.andina.rrhh.adapter.out.storage.S3ObjectStorageAdapter;
import pe.andina.rrhh.application.port.out.ObjectStoragePort;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;
import java.nio.file.Path;

@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class ObjectStorageConfig {

    @Bean
    @ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
    public ObjectStoragePort localObjectStorage(StorageProperties props) {
        return new LocalObjectStorageAdapter(Path.of(props.getLocalRoot()));
    }

    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
    public S3Client s3Client(StorageProperties props) {
        if (props.getBucket() == null || props.getBucket().isBlank()) {
            throw new IllegalStateException("app.storage.bucket es obligatorio cuando app.storage.provider=s3");
        }
        var builder = S3Client.builder()
                .region(Region.of(props.getRegion()));

        if (props.getAccessKey() != null && !props.getAccessKey().isBlank()
                && props.getSecretKey() != null && !props.getSecretKey().isBlank()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(props.getAccessKey(), props.getSecretKey())));
        } else if (props.getProfile() != null && !props.getProfile().isBlank()) {
            builder.credentialsProvider(ProfileCredentialsProvider.create(props.getProfile()));
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.create());
        }

        if (props.getEndpoint() != null && !props.getEndpoint().isBlank()) {
            builder.endpointOverride(URI.create(props.getEndpoint()));
            builder.serviceConfiguration(S3Configuration.builder()
                    .pathStyleAccessEnabled(props.isPathStyleAccess())
                    .build());
        }

        return builder.build();
    }

    @Bean
    @ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
    public ObjectStoragePort s3ObjectStorage(S3Client s3Client, StorageProperties props) {
        return new S3ObjectStorageAdapter(s3Client, props.getBucket());
    }
}
