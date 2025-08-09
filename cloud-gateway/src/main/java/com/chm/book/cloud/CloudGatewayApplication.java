package com.chm.book.cloud;

import com.chm.book.cloud.filter.CustomGatewayFilter;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.openjdk.jol.info.ClassLayout;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.filter.factory.SpringCloudCircuitBreakerFilterFactory;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.DispatcherHandler;
import reactor.core.publisher.Mono;

import java.util.concurrent.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

@SpringBootApplication
@EnableDiscoveryClient
public class CloudGatewayApplication {

	public static void main(String[] args) throws ExecutionException, InterruptedException {
		// 启动Spring应用上下文
		SpringApplication.run(CloudGatewayApplication.class, args);

//		ReentrantLock lock = new ReentrantLock();
//		lock.lock();
//		lock.lock();
//		ExecutorService executorService = Executors.newSingleThreadExecutor();
//        executorService.submit(new Callable<Object>() {
//			@Override
//			public Object call() throws Exception {
//				lock.lock();
//				return null;
//			}
//		});



		Object obj = new Object();          // 普通对象
		int[] arr = new int[10];            // 数组对象
		System.out.println(ClassLayout.parseInstance(obj).toPrintable());
		System.out.println(ClassLayout.parseInstance(arr).toPrintable());

		 synchronized (obj) {
			 System.out.println(ClassLayout.parseInstance(obj).toPrintable());
			 System.out.println(ClassLayout.parseInstance(arr).toPrintable());
		 }

	}
}
