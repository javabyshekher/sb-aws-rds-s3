package in.ashokit.service;

import in.ashokit.entity.Product;
import in.ashokit.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;

@Service
public class ProductService {

    private final S3Client s3Client;

    private final ProductRepository repository;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.region}")
    private String region;

    public ProductService(
            S3Client s3Client,
            ProductRepository repository) {

        this.s3Client = s3Client;
        this.repository = repository;
    }

    public Product createProduct(
            String name, Double price,
            MultipartFile image) throws IOException {

        // 1. Generate unique S3 object name
        String fileName = image.getOriginalFilename();

        String objectKey = "products/" + fileName;

        String objectUrl = "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + objectKey;

        // 2. Create S3 request
        PutObjectRequest putObjectRequest =
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(objectKey)
                        .contentType(image.getContentType())
                        .build();

        // 3. Upload image to S3
        s3Client.putObject(
                putObjectRequest,
                RequestBody.fromInputStream(
                        image.getInputStream(),
                        image.getSize()
                )
        );

        // 4. Save text + S3 objectUrl in RDS
        Product product = new Product();

        product.setName(name);
        product.setPrice(price);
        product.setImageUrl(objectUrl);

        return repository.save(product);
    }
}
