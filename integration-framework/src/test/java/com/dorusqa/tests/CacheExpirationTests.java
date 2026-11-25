
package com.dorusqa.tests;

import java.util.concurrent.TimeUnit;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.dorusqa.base.BaseTest;
import com.dorusqa.containers.TestInfrastructure;
import com.dorusqa.service.ProductService;
import com.dorusqa.testdata.TestDataProvider;

import codesmash.test_metadata.TestCase;
import io.restassured.response.Response;

/*
 * Check the TTL configuration and expiration behaviour of cached products.
 */

public class CacheExpirationTests extends BaseTest {

	private final ProductService productService = new ProductService();
	private static final long CONFIGURED_TTL = 600;

	@Test(groups = { "Cache-Expiration" }, dataProvider = "newProductData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_EXPIRATION_001", name = "Verify cached product expiration time")
	public void verifyCachedProductExpirationTime (Long productId, String redisKey, String sku, String name) {

		// First GET request - populate Redis cache
		Response getResponse = productService.getProductById(productId);

		// Verify the request was successful and the product is cached
		Assert.assertEquals(getResponse.statusCode(), 200);
		Assert.assertTrue(TestInfrastructure.getRedisTemplate().hasKey(redisKey));

		// Retrieve the remaining TTL of the cached product
		long remainingTTL = TestInfrastructure.getRedisTemplate().getExpire(redisKey, TimeUnit.SECONDS);

		// Verify the cached product has a valid expiration time and does not exceed the configured amount
		Assert.assertTrue(remainingTTL > 0, "Cached product should have a positive expiration time");
		Assert.assertTrue(remainingTTL <= CONFIGURED_TTL, "Cached product TTL should not exceed" + CONFIGURED_TTL + "seconds");
	}

	@Test(groups = {"Cache-Expiration-Manual" }, dataProvider = "newProductData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_EXPIRATION_002", name = "Cached product is removed after TTL expiration")
	public void cachedProductIsRemovedAfterTTLExpiration(Long productId, String redisKey, String sku, String name) {

		// Manual test - verify that the cached product expires after 10 minutes
		throw new SkipException("Manual test - Cached product expires after x minutes");

	}

}
