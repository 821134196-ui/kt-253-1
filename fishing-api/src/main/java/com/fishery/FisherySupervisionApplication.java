package com.fishery;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan(basePackages = {
        "com.fishery.vessel.mapper",
        "com.fishery.voyage.mapper",
        "com.fishery.sea.mapper",
        "com.fishery.portreturn.mapper",
        "com.fishery.compliance.mapper"
})
public class FisherySupervisionApplication {

    public static void main(String[] args) {
        SpringApplication.run(FisherySupervisionApplication.class, args);
    }
}
