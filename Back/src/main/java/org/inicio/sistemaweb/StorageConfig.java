package org.inicio.sistemaweb;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfig {

    /** Solo para desarrollo local (por ejemplo, Azurite). */
    @Value("${azure.storage.connection-string}")
    private String connectionString;

    /** En Azure se usa el endpoint junto con la identidad administrada, sin claves. */
    @Value("${azure.storage.endpoint}")
    private String endpoint;

    @Bean
    public BlobServiceClient blobServiceClient() {
        BlobServiceClientBuilder builder = new BlobServiceClientBuilder();
        if (!connectionString.isBlank()) {
            return builder.connectionString(connectionString).buildClient();
        }
        if (endpoint.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar AZURE_STORAGE_ENDPOINT o AZURE_STORAGE_CONNECTION_STRING");
        }
        return builder
                .endpoint(endpoint)
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient();
    }
}
