package com.dorusqa.service;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import com.dorusqa.base.BaseService;
import com.dorusqa.testdata.request.ProductRequest;

public class ProductService {

    // Static Routes
    private static final String GET_ALL_PRODUCTS_ROUTE = "/api/products";
    private static final String GET_SINGLE_PRODUCT_ROUTE = "/api/products/{id}";
    private static final String CREATE_PRODUCT_ROUTE = "/api/products";
    private static final String UPDATE_PRODUCT_ROUTE = "/api/products/{id}";
    private static final String DELETE_PRODUCT_ROUTE = "/api/products/{id}";

    public Response getAllProducts() {

        return BaseService.newInit()
                .when()
                .get(GET_ALL_PRODUCTS_ROUTE);
    }

    public Response getProductById(Long id) {

        return BaseService.newInit()
                .pathParam("id", id)
                .when()
                .get(GET_SINGLE_PRODUCT_ROUTE);
    }

    public Response createProduct(ProductRequest productRequest) {

        return BaseService.newInit()
                .contentType(ContentType.JSON)
                .body(productRequest)
                .when()
                .post(CREATE_PRODUCT_ROUTE);
    }

    public Response updateProduct(ProductRequest productRequest, Long id) {

        return BaseService.newInit()
                .pathParam("id", id)
                .contentType(ContentType.JSON)
                .body(productRequest)
                .when()
                .put(UPDATE_PRODUCT_ROUTE);
    }

    public Response deleteProduct(Long id) {

        return BaseService.newInit()
                .pathParam("id", id)
                .when()
                .delete(DELETE_PRODUCT_ROUTE);
    }
}