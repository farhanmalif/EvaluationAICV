package com.test.EvaluationAICV.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);      // Number of threads
        executor.setMaxPoolSize(6);       // Max threads
        executor.setQueueCapacity(10);    // Queue limit for pending process
        executor.setThreadNamePrefix("EvalJob-");
        executor.initialize();
        return executor;
    }
}
