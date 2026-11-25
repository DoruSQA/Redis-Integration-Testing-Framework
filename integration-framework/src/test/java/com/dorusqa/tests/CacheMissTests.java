
package com.dorusqa.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.dorusqa.base.BaseTest;
import com.dorusqa.containers.TestInfrastructure;
import com.dorusqa.service.ProductService;
import com.dorusqa.testdata.TestDataProvider;

import codesmash.test_metadata.TestCase;
import io.restassured.response.Response;

/*
 * Check the behaviour when the product doesn't exists in the Redis
 */

public class CacheMissTests extends BaseTest {

	private final ProductService productService = new ProductService();

	@Test(groups = {"Cache-Miss"}, dataProvider = "newProductData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_MISS_001", name = "Check product caching after first retrieval")
	public void cacheProductAfterFirstRetrieval(Long productId, String redisKey, String sku, String name) {

		// Verify the product is not cached before the first GET request
		Assert.assertEquals(TestInfrastructure.getRedisTemplate().hasKey(redisKey), false);

		// Retrieve the product through the REST API (cache miss)
		Response getResponse = productService.getProductById(productId);

		// Verify the API response
		Assert.assertEquals(getResponse.statusCode(), 200);
		Assert.assertEquals(getResponse.jsonPath().getString("sku"), sku);
		Assert.assertEquals(getResponse.jsonPath().getString("name"), name);

		// Verify the product has been stored in Redis
		Assert.assertEquals(TestInfrastructure.getRedisTemplate().hasKey(redisKey), true);
	}

	@Test(groups = {"Cache-Miss"}, dataProvider = "nonExistingProductData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_MISS_002", name = "Attempt caching a non-existing product")
	public void cacheToANotCacheNonExistingProduct(Long nonExistingProductId, String nonExistingRedisKey) {

		// Attempt to retrieve the non-existing product
		Response getResponse = productService.getProductById(nonExistingProductId);

		// Verify the API returns 404 Not Found
		Assert.assertEquals(getResponse.statusCode(), 404);

		// Verify no cache entry was created in Redis
		Assert.assertEquals(TestInfrastructure.getRedisTemplate().hasKey(nonExistingRedisKey), false);
	}
}
