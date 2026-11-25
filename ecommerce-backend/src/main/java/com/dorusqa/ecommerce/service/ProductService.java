
package com.dorusqa.ecommerce.service;

import com.dorusqa.ecommerce.exception.ProductNotFoundException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import com.dorusqa.ecommerce.exception.DuplicateProductException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dorusqa.ecommerce.entity.Product;
import com.dorusqa.ecommerce.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public Product createProduct(Product product) {
		if (productRepository.existsBySku(product.getSku())) {
			throw new DuplicateProductException("Product with SKU " + product.getSku() + " already exists.");
		}

		return productRepository.save(product);
	}

	@Cacheable(value = "products", key = "#p0")
	@Transactional(readOnly = true)
	public Product getProductById(Long id) {
		return productRepository.findById(id)
				.orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
	}

	@Transactional(readOnly = true)
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	@CacheEvict(value = "products", key = "#p0")
	public Product updateProduct(Long id, Product updatedProduct) {
		Product existingProduct = getProductById(id);

		if (!existingProduct.getSku().equals(updatedProduct.getSku())
				&& productRepository.existsBySku(updatedProduct.getSku())) {
			throw new IllegalArgumentException("Product with SKU " + updatedProduct.getSku() + " already exists.");
		}

		existingProduct.setSku(updatedProduct.getSku());
		existingProduct.setName(updatedProduct.getName());
		existingProduct.setDescription(updatedProduct.getDescription());
		existingProduct.setCategory(updatedProduct.getCategory());
		existingProduct.setPrice(updatedProduct.getPrice());
		existingProduct.setQuantity(updatedProduct.getQuantity());

		return productRepository.save(existingProduct);
	}
	
	@CacheEvict(value = "products", key = "#p0")
	public void deleteProduct(Long id) {
		Product product = getProductById(id);
		productRepository.delete(product);
	}
}
