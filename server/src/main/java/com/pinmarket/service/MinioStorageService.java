package com.pinmarket.service;

import java.io.InputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;

@Service
public class MinioStorageService {

    private final S3Client client;
    private final S3Presigner presigner;
    private final String bucket;

    public MinioStorageService(
            S3Client client,
            S3Presigner presigner,
            @Value("${app.minio.bucket}") String bucket) {
        this.client = client;
        this.presigner = presigner;
        this.bucket = bucket;
    }

    public void initialize() {
        try {
            client.headBucket(HeadBucketRequest.builder()
                    .bucket(bucket)
                    .build());
        } catch (S3Exception e) {
            if (e.statusCode() != 404) {
                throw new IllegalStateException(
                        "Storage bucket verification failed", e);
            }

            try {
                client.createBucket(CreateBucketRequest.builder()
                        .bucket(bucket)
                        .build());
            } catch (Exception createError) {
                throw new IllegalStateException(
                        "Storage bucket initialization failed", createError);
            }
        }
    }

    public void put(String key, String type, byte[] bytes) throws Exception {
        client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType(type)
                        .build(),
                RequestBody.fromBytes(bytes));
    }

    public void put(
            String key, String type, InputStream stream, long size)
            throws Exception {
        client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .contentType(type)
                        .build(),
                RequestBody.fromInputStream(stream, size));
    }

    public InputStream read(String key) throws Exception {
        ResponseInputStream<GetObjectResponse> response =
                client.getObject(GetObjectRequest.builder()
                        .bucket(bucket)
                        .key(key)
                        .build());
        return response;
    }

    public void delete(String key) throws Exception {
        client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build());
    }

    public String presigned(String key) throws Exception {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest =
                GetObjectPresignRequest.builder()
                        .signatureDuration(Duration.ofHours(1))
                        .getObjectRequest(getRequest)
                        .build();

        return presigner.presignGetObject(presignRequest)
                .url()
                .toString();
    }
}
