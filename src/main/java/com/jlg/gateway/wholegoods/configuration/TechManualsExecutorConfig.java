package com.jlg.gateway.wholegoods.configuration;

import java.util.List;
import java.util.Map;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Thread pools for the tech manuals endpoints:
 * <ul>
 * <li>techManualsDamExecutor: the parallel DAM calls of GET /api/v1/tech-manuals/updated</li>
 * <li>techManualsBulkLoadExecutor: the background jobs of POST /api/v1/tech-manuals/bulk-load</li>
 * </ul>
 */
@Configuration
public class TechManualsExecutorConfig {

	private static final int DAM_THREADS = 4;

	@Bean(name = "techManualsDamExecutor", destroyMethod = "shutdown")
	public ExecutorService techManualsDamExecutor() {
		AtomicInteger counter = new AtomicInteger(1);
		ThreadFactory threadFactory = runnable -> {
			Thread thread = new Thread(runnable, "techmanuals-dam-" + counter.getAndIncrement());
			thread.setDaemon(true);
			return thread;
		};
		ExecutorService delegate = Executors.newFixedThreadPool(DAM_THREADS, threadFactory);
		return wrapWithMdc(delegate);
	}

	/**
	 * One thread per bulk-load job, started immediately.
	 * Idle threads end after 60 seconds.
	 * The MDC (including jlg-trace-id) of the submitting request thread is copied onto the job thread.
	 */
	@Bean(name = "techManualsBulkLoadExecutor")
	public ThreadPoolTaskExecutor techManualsBulkLoadExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(0);
		executor.setMaxPoolSize(Integer.MAX_VALUE);
		executor.setQueueCapacity(0);
		executor.setKeepAliveSeconds(60);
		executor.setThreadNamePrefix("techmanuals-bulkload-");
		executor.setTaskDecorator(mdcCopyingDecorator());
		// Shutdown is coordinated by BulkLoadJobRunner (@PreDestroy), which runs before this bean is destroyed.
		executor.setWaitForTasksToCompleteOnShutdown(false);
		// initialize() is called by Spring (afterPropertiesSet)
		return executor;
	}

	/** Copies the submitting thread's MDC onto each worker task and clears it when the task ends. */
	private static ExecutorService wrapWithMdc(ExecutorService delegate) {
		TaskDecorator decorator = mdcCopyingDecorator();
		return new AbstractExecutorService() {
			@Override
			public void execute(Runnable command) {
				delegate.execute(decorator.decorate(command));
			}

			@Override
			public void shutdown() {
				delegate.shutdown();
			}

			@Override
			public List<Runnable> shutdownNow() {
				return delegate.shutdownNow();
			}

			@Override
			public boolean isShutdown() {
				return delegate.isShutdown();
			}

			@Override
			public boolean isTerminated() {
				return delegate.isTerminated();
			}

			@Override
			public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
				return delegate.awaitTermination(timeout, unit);
			}
		};
	}

	/** Copies the submitting thread's MDC onto the worker thread and clears it when the task ends. */
	private static TaskDecorator mdcCopyingDecorator() {
		return runnable -> {
			Map<String, String> context = MDC.getCopyOfContextMap();
			return () -> {
				if (context != null) {
					MDC.setContextMap(context);
				}
				try {
					runnable.run();
				} finally {
					MDC.clear();
				}
			};
		};
	}
}
