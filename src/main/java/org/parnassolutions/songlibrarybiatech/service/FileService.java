package org.parnassolutions.songlibrarybiatech.service;

import io.minio.*;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {
    private final MinioClient minioClient;

    private static final String SONGS_BUCKET = "songs";
    private static final String IMAGES_BUCKET = "images";

    @PostConstruct
    public void init() {
        try {
            createBucketIfNotExists(SONGS_BUCKET);
            createBucketIfNotExists(IMAGES_BUCKET);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize buckets", e);
        }
    }

    public String uploadSong(MultipartFile file) {
        return uploadFile(SONGS_BUCKET, file);
    }

    public String uploadImage(MultipartFile file) {
        return uploadFile(IMAGES_BUCKET, file);
    }

    public InputStream getSong(String fileName) {
        return getFile(SONGS_BUCKET, fileName);
    }

    public InputStream getImage(String fileName) {
        return getFile(IMAGES_BUCKET, fileName);
    }

    public String getSongPresignedUrl(String filename) {
        return getPresignedUrl(SONGS_BUCKET, filename);
    }

    public String getImagePresignedUrl(String filename) {
        return getPresignedUrl(IMAGES_BUCKET, filename);
    }

    private void createBucketIfNotExists(String bucketName) throws Exception {
        boolean isExist = minioClient.bucketExists(BucketExistsArgs.builder()
                .bucket(bucketName)
                .build());
        if (!isExist) {
            minioClient.makeBucket(MakeBucketArgs.builder()
                    .bucket(bucketName)
                    .build());
        }
    }

    private String generateUuidWithExtension(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));

        return UUID.randomUUID() + extension;
    }

    private String uploadFile(String bucketName, MultipartFile file) {
        String fileName = generateUuidWithExtension(file);

        try(InputStream is = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(is, file.getSize(), -1)
                            .contentType(file.getContentType())
                    .build()
            );
            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload file", e);
        }
    }

    private InputStream getFile(String bucketName, String fileName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to download file", e);
        }
    }

    private String getPresignedUrl(String bucketName, String fileName) {
        try {
            String presignedUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(fileName)
                            .build()
            );
//            return presignedUrl.replace("http://minio:9000", "http://localhost:9000");
            return presignedUrl;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate presigned URL", e);
        }
    }
}
