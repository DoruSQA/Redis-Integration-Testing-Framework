
package com.dorusqa.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.dorusqa.base.BaseTest;
import com.dorusqa.containers.TestInfrastructure;
import com.dorusqa.service.ProductService;
import com.dorusqa.testdata.TestDataProvider;

import codesmash.test_metadata.TestCase;
import io.restassured.response.Response;

/*
 * Check the behaviour when the product already exists in Redis.
 */

public class CacheHitTests extends BaseTest {

	private final ProductService productService = new ProductService();
	
	@BeforeMethod
	public void resetHibernateStatistics() {
		
		// Reset Hibernate statistics before the test
	    TestInfrastructure.getHibernateStatistics().clear(); // reseting the SQL statement contor
	}

	@Test(groups = { "Cache-Hit" }, dataProvider = "newProductData", dataProviderClass = TestDataProvider.class)
	@TestCase(id = "CACHE_HIT_001", name = "Subsequent product retrieval uses cached data")
	public void subsequentProductRetrievalUsesCachedData(Long productId, String redisKey, String sku,String name) {

		// First GET request - triggers a cache miss (read from DB)
		Response firstResponse = productService.getProductById(productId);

		// Verify the first API response body
		Assert.assertEquals(firstResponse.statusCode(), 200);
		Assert.assertEquals(firstResponse.jsonPath().getString("sku"), sku);
		Assert.assertEquals(firstResponse.jsonPath().getString("name"), name);

		// Verify the product has been stored in Redis
		Assert.assertEquals(TestInfrastructure.getRedisTemplate().hasKey(redisKey), true);

		// Capture the number of SQL statements after the first GET
		long queryCountAfterFirstGet = TestInfrastructure.getHibernateStatistics().getPrepareStatementCount(); // 1

		// Second GET request - should trigger a cache hit
		Response secondResponse = productService.getProductById(productId);

		// Compare both JSON response bodies
		Assert.assertEquals(secondResponse.jsonPath().getMap("$"), firstResponse.jsonPath().getMap("$"));

		// Capture the number of SQL statements after the second GET
		long queryCountAfterSecondGet = TestInfrastructure.getHibernateStatistics().getPrepareStatementCount();

		// Verify that the second GET did not execute additional SQL statements
		Assert.assertEquals(queryCountAfterSecondGet, queryCountAfterFirstGet, "A cache hit should not trigger an additional SQL query");
	}
}
