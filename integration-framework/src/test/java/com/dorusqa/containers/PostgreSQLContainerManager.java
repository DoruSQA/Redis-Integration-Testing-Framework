package com.dorusqa.containers;

import org.testcontainers.containers.PostgreSQLContainer;

public class PostgreSQLContainerManager {

	private static final String IMAGE = "postgres:17";

	private static final String DATABASE = "ecommerce";
	private static final String USERNAME = "ecommerce";
	private static final String PASSWORD = "local_dev_password";

	private static PostgreSQLContainer<?> postgres;

	@SuppressWarnings("resource")
	public static void start() {

		postgres = new PostgreSQLContainer<>(IMAGE).withDatabaseName(DATABASE).withUsername(USERNAME)
				.withPassword(PASSWORD);

		postgres.start();
	}

	public static void stop() {

		if (postgres != null && postgres.isRunning()) {
			postgres.stop();
		}
	}

	public static String getJdbcUrl() {
		return postgres.getJdbcUrl();
	}

	public static String getUsername() {
		return postgres.getUsername();
	}

	public static String getPassword() {
		return postgres.getPassword();
	}
}