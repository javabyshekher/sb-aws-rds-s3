package in.ashokit.controller;

import in.ashokit.entity.Product;
import in.ashokit.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
public class PostRestController {
    private final ProductService service;

    public PostRestController(ProductService service) {
        this.service = service;
    }

    @PostMapping(value = "/create", consumes = "multipart/form-data")
    public ResponseEntity<Product> create(@RequestParam String name, @RequestParam Double price,
                                          @RequestParam MultipartFile image) {
        try {
            Product saved = service.createProduct(name,price, image);
            return new ResponseEntity<>(saved, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
