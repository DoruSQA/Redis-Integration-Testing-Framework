
package com.dorusqa.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.dorusqa.ecommerce.dto.ProductRequest;
import com.dorusqa.ecommerce.dto.ProductResponse;
import com.dorusqa.ecommerce.entity.Product;
import com.dorusqa.ecommerce.mapper.ProductMapper;
import com.dorusqa.ecommerce.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;
	private final ProductMapper productMapper;

	public ProductController(ProductService productService, ProductMapper productMapper) {

		this.productService = productService;
		this.productMapper = productMapper;
	}

	@PostMapping
	public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {

		var product = productMapper.toEntity(request);
		var createdProduct = productService.createProduct(product);

		return ResponseEntity.status(HttpStatus.CREATED).body(productMapper.toResponse(createdProduct));
	}

	@GetMapping("/{id}")
	public ResponseEntity<ProductResponse> getProductById(@PathVariable("id") Long id) {

		var product = productService.getProductById(id);

		return ResponseEntity.ok(productMapper.toResponse(product));
	}

	@GetMapping
	public ResponseEntity<List<ProductResponse>> getAllProducts() {

		var products = productService.getAllProducts();

		var response = products.stream().map(productMapper::toResponse).toList();

		return ResponseEntity.ok(response);
	}

	@PutMapping("/{id}")
	public ResponseEntity<ProductResponse> updateProduct(@PathVariable("id") Long id,
			@Valid @RequestBody ProductRequest request) {

		Product product = productService.updateProduct(id, productMapper.toEntity(request));

		return ResponseEntity.ok(productMapper.toResponse(product));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {

		productService.deleteProduct(id);

		return ResponseEntity.noContent().build();
	}
}
