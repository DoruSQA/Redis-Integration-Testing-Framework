package com.dorusqa.containers;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

public class RedisContainerManager {

	private static final String IMAGE = "redis:7";
	private static final int REDIS_PORT = 6379;

	private static GenericContainer<?> redis;

	@SuppressWarnings("resource")
	public static void start() {

		redis = new GenericContainer<>(DockerImageName.parse(IMAGE)).withExposedPorts(REDIS_PORT);

		redis.start();
	}

	public static void stop() {

		if (redis != null && redis.isRunning()) {
			redis.stop();
		}
	}

	public static String getHost() {
		return redis.getHost();
	}

	public static Integer getPort() {
		return redis.getMappedPort(REDIS_PORT);
	}
}