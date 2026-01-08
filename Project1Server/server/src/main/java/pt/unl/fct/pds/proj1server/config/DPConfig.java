package pt.unl.fct.pds.proj1server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.atomic.AtomicReference;

@Configuration
public class DPConfig {

    @Value("${dp.epsilon:1.0}")
    private double epsilon;

    @Value("${dp.budget.total:5.0}")
    private double totalBudget;

    @Bean
    public AtomicReference<Double> remainingBudget() {
        return new AtomicReference<>(totalBudget);
    }

    @Bean
    public double epsilon() {
        return epsilon;
    }
}
