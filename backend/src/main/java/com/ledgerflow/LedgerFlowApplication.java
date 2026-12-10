package com.ledgerflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * LedgerFlow — real-time payment processing &amp; fraud detection.
 * Personal portfolio project by Anudeep S. Not affiliated with any employer.
 */
@SpringBootApplication
@EnableKafka
public class LedgerFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(LedgerFlowApplication.class, args);
    }
}
