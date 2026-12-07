package ma.enset.mcpserverservice;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class McpServerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(McpServerServiceApplication.class, args);
    }

    /** Plain builder for Spring infrastructure (the Eureka client builds its own RestClient from the primary builder). */
    @Bean
    @Primary
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    /** Resolves http://beneficiary-service and http://transfer-service through Eureka. */
    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    ToolCallbackProvider bankTools(BankReadTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
