package com.miser.moneyTracker.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.ServerSideEncryption;

import java.net.URI;

/**
 * S3-compatible object storage: MinIO when self-hosting, Amazon S3 in AWS.
 * Set an endpoint for MinIO; leave it blank for AWS. Without explicit keys the
 * AWS default credential chain (instance role, env) is used.
 */
@Slf4j
@Component(StatementStorage.RAW_STORAGE)
@ConditionalOnProperty(name = "app.storage.type", havingValue = "s3")
public class S3StatementStorage implements StatementStorage {

    private final String bucket;
    private final boolean sse;
    private final S3Client client;

    public S3StatementStorage(
            @Value("${app.storage.s3.bucket}") String bucket,
            @Value("${app.storage.s3.endpoint:}") String endpoint,
            @Value("${app.storage.s3.region:us-east-1}") String region,
            @Value("${app.storage.s3.access-key:}") String accessKey,
            @Value("${app.storage.s3.secret-key:}") String secretKey,
            @Value("${app.storage.s3.create-bucket:false}") boolean createBucket,
            // MinIO does not support SSE-S3 without a KMS; AWS S3 encrypts with it.
            @Value("${app.storage.s3.server-side-encryption:true}") boolean sse) {
        this.bucket = bucket;
        this.sse = sse;
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(!accessKey.isBlank()
                        ? StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))
                        : DefaultCredentialsProvider.builder().build());
        if (!endpoint.isBlank()) builder.endpointOverride(URI.create(endpoint)).forcePathStyle(true);
        this.client = builder.build();
        if (createBucket) ensureBucket();
    }

    private void ensureBucket() {
        try {
            client.headBucket(b -> b.bucket(bucket));
        } catch (NoSuchBucketException e) {
            log.info("Creating statement bucket {}", bucket);
            client.createBucket(b -> b.bucket(bucket));
        }
    }

    @Override
    public String store(long userId, String filename, byte[] content, String contentType) {
        String key = StorageKeys.storageKey(userId, filename);
        client.putObject(put -> {
            put.bucket(bucket).key(key).contentType(contentType != null ? contentType : "application/octet-stream");
            if (sse) put.serverSideEncryption(ServerSideEncryption.AES256);
        }, RequestBody.fromBytes(content));
        return key;
    }

    @Override
    public byte[] load(String key) {
        return client.getObjectAsBytes(get -> get.bucket(bucket).key(key)).asByteArray();
    }

    @Override
    public void delete(String key) {
        client.deleteObject(d -> d.bucket(bucket).key(key));
    }
}
