package ru.shtvcamp.summer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class ShtvSummerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShtvSummerApplication.class, args);
    }

}
