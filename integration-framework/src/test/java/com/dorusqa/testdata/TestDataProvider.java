
package com.dorusqa.testdata;

import java.math.BigDecimal;
import java.util.UUID;

import org.testng.annotations.DataProvider;

import com.dorusqa.service.ProductService;
import com.dorusqa.testdata.request.ProductRequest;

import io.restassured.response.Response;

public class TestDataProvider {

	private final ProductService productService = new ProductService();

	@DataProvider(name = "newProductData")
	public Object[][] newProductData() {

		// Generate unique test data
		UUID uniqueUUID = UUID.randomUUID();
		String sku = "QA-REDIS-" + uniqueUUID;
		String name = "Redis Cache Miss Product " + uniqueUUID;

		// Prepare product request
		ProductRequest product = new ProductRequest(sku, name, "Product created for cache miss testing", "Electronics",
				new BigDecimal("1299.99"), 25);

		// Create product through REST API
		Response createResponse = productService.createProduct(product);

		// Verify successful product creation
		if (createResponse.statusCode() != 201) {
			throw new AssertionError("Product creation failed. Status code: " + createResponse.statusCode());
		}

		// Extract product ID and construct Redis key
		Long productId = createResponse.jsonPath().getLong("id");
		String redisKey = "products::" + productId;

		return new Object[][] { { productId, redisKey, sku, name } };
	}

	@DataProvider(name = "nonExistingProductData")
	public Object[][] nonExistingProductData() {

		Long nonExistingProductId = Long.MAX_VALUE;
		String nonExistingRedisKey = "products::" + nonExistingProductId;

		return new Object[][] { { nonExistingProductId, nonExistingRedisKey } };
	}

	@DataProvider(name = "productUpdateData")
	public Object[][] productUpdateData() {

		UUID uniqueUUID = UUID.randomUUID();
		String sku = "QA-REDIS-" + uniqueUUID;
		String name = "Redis Test Product " + uniqueUUID;

		ProductRequest product = new ProductRequest(sku, name, "Product created for Redis integration testing",
				"Electronics", new BigDecimal("1299.99"), 25);

		Response createResponse = productService.createProduct(product);

		if (createResponse.statusCode() != 201) {
			throw new AssertionError("Product creation failed. Status code: " + createResponse.statusCode());
		}

		Long productId = createResponse.jsonPath().getLong("id");
		String redisKey = "products::" + productId;

		ProductRequest updatedProduct = new ProductRequest(sku, name + " Updated", "Updated product description",
				"Electronics", new BigDecimal("1499.99"), 30);

		return new Object[][] { { productId, redisKey, updatedProduct } };
	}
}
