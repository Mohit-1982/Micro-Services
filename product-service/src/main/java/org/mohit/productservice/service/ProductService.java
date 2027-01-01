package org.mohit.productservice.service;

import lombok.RequiredArgsConstructor;
import org.mohit.productservice.dto.ProductRequest;
import org.mohit.productservice.dto.ProductResponse;
import org.mohit.productservice.entity.Product;
import org.mohit.productservice.exception.DuplicateProductSkuException;
import org.mohit.productservice.exception.ProductNotFoundException;
import org.mohit.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest productRequest) {

        String sku = normalizeSku(productRequest.sku());

        if (productRepository.existsBySku(sku)) {

            throw new DuplicateProductSkuException("Product already exists with SKU : " + sku);
        }

        Product product = new Product();

        product.setName(productRequest.name().trim());
        product.setSku(sku);
        product.setDescription(productRequest.description().trim());
        product.setPrice(productRequest.price());
        product.setStockQuantity(productRequest.stockQuantity());

        Product savedProduct = productRepository.save(product);

        return mapToProductResponse(savedProduct);
    }

    public List<ProductResponse> getAllProducts() {

        return productRepository
                .findAll()
                .stream()
                .map(this::mapToProductResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {

        Product product = productRepository
                .findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("product does not exists with id " + id));

        return mapToProductResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {

        Product product = productRepository
                .findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("product does not exists with id " + id));

        String sku = normalizeSku(productRequest.sku());

        if (productRepository.existsBySkuAndIdNot(id, sku)) {

            throw new DuplicateProductSkuException("Product already exists with SKU : " + sku);
        }

        product.setName(productRequest.name().trim());
        product.setSku(sku);
        product.setDescription(productRequest.description().trim());
        product.setPrice(productRequest.price());
        product.setStockQuantity(productRequest.stockQuantity());

        Product savedProduct = productRepository.save(product);

        return mapToProductResponse(savedProduct);
    }

    @Transactional
    public void deleteProductById(Long id) {

        Product product = productRepository
                .findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("product does not exists with id " + id));

        productRepository.delete(product);
    }

    private ProductResponse mapToProductResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity()
        );
    }

    private String normalizeSku(String sku) {

        return sku.trim().toLowerCase(Locale.ROOT);
    }
}
