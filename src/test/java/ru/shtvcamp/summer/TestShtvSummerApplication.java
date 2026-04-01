package ru.shtvcamp.summer;

import org.springframework.boot.SpringApplication;
import ru.shtvcamp.summer.config.TestcontainersConfiguration;

public class TestShtvSummerApplication {

    public static void main(String[] args) {
        SpringApplication.from(ShtvSummerApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
