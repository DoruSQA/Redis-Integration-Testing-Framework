
package com.dorusqa.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.dorusqa.base.BaseTest;
import com.dorusqa.containers.TestInfrastructure;
import com.dorusqa.service.ProductService;
import com.dorusqa.testdata.TestDataProvider;
import com.dorusqa.testdata.request.ProductRequest;

import codesmash.test_metadata.TestCase;
import io.restassured.response.Response;

/*
 * Check the behaviour when a cached product is updated or deleted.
 */

public class CacheInvalidationTests extends BaseTest {

	private final ProductService productService = new ProductService();

	@Test(groups = {"Cache-Invalidation" }, dataProvider = "productUpdateData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_INVALIDATION_001", name = "Updating product invalidates its cached entry")
	public void invalidateCacheEntryAfterProductUpdate(Long productId, String redisKey, ProductRequest updatedProduct) {

		// First GET request - populate Redis cache
		Response getResponse = productService.getProductById(productId);

		// Verify the request was successful and the product is cached
		Assert.assertEquals(getResponse.statusCode(), 200);
		Assert.assertTrue(TestInfrastructure.getRedisTemplate().hasKey(redisKey));

		// Update product - should evict its Redis cache entry
		Response updateResponse = productService.updateProduct(updatedProduct, productId);

		// Verify the request was successful and the cached entry has been removed
		Assert.assertEquals(updateResponse.statusCode(), 200);
		Assert.assertFalse(TestInfrastructure.getRedisTemplate().hasKey(redisKey));
	}

	@Test(groups = {"Cache-Invalidation" }, dataProvider = "newProductData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_INVALIDATION_002", name = "Deleting product invalidates its cached entry")
	public void invalidateCacheEntryAfterProductDeletion(Long productId, String redisKey, String sku, String name) {

		// First GET request - populate Redis cache
		Response getResponse = productService.getProductById(productId);

		// Verify the request was successful and the product is cached
		Assert.assertEquals(getResponse.statusCode(), 200);
		Assert.assertTrue(TestInfrastructure.getRedisTemplate().hasKey(redisKey));

		// Delete the product - this should invalidate its cache entry
		Response deleteResponse = productService.deleteProduct(productId);

		// Verify the request was successful and the cached entry has been removed
		Assert.assertEquals(deleteResponse.statusCode(), 204);
		Assert.assertFalse(TestInfrastructure.getRedisTemplate().hasKey(redisKey));
	}

	@Test(groups = {"Cache-Invalidation" }, dataProvider = "productUpdateData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_INVALIDATION_003", name = "Cache repopulation after successful resource update")
	public void properCacheRepopulationAfterUpdate(Long productId, String redisKey, ProductRequest updatedProduct) {

		// First GET request - populate Redis cache
		Response getResponse = productService.getProductById(productId);

		// Verify the request was successful and the product is cached
		Assert.assertEquals(getResponse.statusCode(), 200);
		Assert.assertTrue(TestInfrastructure.getRedisTemplate().hasKey(redisKey));

		// Update the product - this should invalidate its cache entry
		Response updateResponse = productService.updateProduct(updatedProduct, productId);

		// Verify the request was successful and the cached entry has been removed
		Assert.assertEquals(updateResponse.statusCode(), 200);
		Assert.assertFalse(TestInfrastructure.getRedisTemplate().hasKey(redisKey));

		// Retrieve the updated product - this should repopulate the Redis cache
		Response updatedGetResponse = productService.getProductById(productId);

		// Verify the request was successful and it's response body cotent
		Assert.assertEquals(updatedGetResponse.statusCode(), 200);
		Assert.assertEquals(updatedGetResponse.jsonPath().getString("name"), updatedProduct.getName());
		Assert.assertEquals(updatedGetResponse.jsonPath().getString("price"), updatedProduct.getPrice().toString());
		Assert.assertEquals(updatedGetResponse.jsonPath().getInt("quantity"), updatedProduct.getQuantity());

		// Verify that the updated product has been cached again
		Assert.assertTrue(TestInfrastructure.getRedisTemplate().hasKey(redisKey));
	}

}
