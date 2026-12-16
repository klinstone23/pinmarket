package com.pinmarket.service;
import io.minio.*;import io.minio.http.Method;import java.io.*;import java.util.concurrent.TimeUnit;import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Service;
@Service public class MinioStorageService {
 private final MinioClient client;private final String bucket;
 public MinioStorageService(MinioClient c,@Value("${app.minio.bucket}") String bucket){client=c;this.bucket=bucket;}
 public void initialize(){try{if(!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build()))client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());}catch(Exception e){throw new IllegalStateException("MinIO bucket initialization failed",e);}}
 public void put(String key,String type,byte[] bytes)throws Exception{client.putObject(PutObjectArgs.builder().bucket(bucket).object(key).stream(new ByteArrayInputStream(bytes),bytes.length,-1).contentType(type).build());}
 public void put(String key,String type,InputStream stream,long size)throws Exception{client.putObject(PutObjectArgs.builder().bucket(bucket).object(key).stream(stream,size,-1).contentType(type).build());}
 public InputStream read(String key)throws Exception{return client.getObject(GetObjectArgs.builder().bucket(bucket).object(key).build());}
 public void delete(String key)throws Exception{client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(key).build());}
 public String presigned(String key)throws Exception{return client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().method(Method.GET).bucket(bucket).object(key).expiry(1,TimeUnit.HOURS).build());}
}
