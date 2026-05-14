package br.com.jagucheski.batchstudy.init;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
		"br.com.jagucheski.batchstudy.config",
})
public class BatchstudyApplication {

    public static void main(String[] args) {
        SpringApplication.run(BatchstudyApplication.class, args);
    }

}



