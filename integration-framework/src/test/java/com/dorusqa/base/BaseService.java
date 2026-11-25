package com.dorusqa.base;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;

import com.dorusqa.containers.TestInfrastructure;

public class BaseService {

    public static RequestSpecification newInit() {

        return RestAssured.given()
                .baseUri("http://localhost")
                .port(TestInfrastructure.getPort());
    }
}