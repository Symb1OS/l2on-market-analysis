package ru.namibios.lineage.l2on_market_analysis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class L2onMarketAnalysisApplication {

    public static void main(String[] args) {
        SpringApplication.run(L2onMarketAnalysisApplication.class, args);
    }

}