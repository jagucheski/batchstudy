package br.com.jagucheski.batchstudy.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@EntityScan(basePackages = "br.com.jagucheski.batchstudy.model")
public class JpaRepositoriesConfig {
}
