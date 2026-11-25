package com.dorusqa.base;

import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import com.dorusqa.containers.TestInfrastructure;

public class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void setUpSuite() {

        TestInfrastructure.start();
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {

        TestInfrastructure.stop();
    }
}