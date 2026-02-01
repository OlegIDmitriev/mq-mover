package com.dmitriev.i.oleg.mq.mover;

import com.dmitriev.i.oleg.mq.mover.service.MoveService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan(basePackages = "com.dmitriev.i.oleg.mq.mover.config.properties")
public class MqMoverApplication {

    static void main(String[] args) {
        var context = SpringApplication.run(MqMoverApplication.class, args);
        var service = context.getBean(MoveService.class);
        service.move();
    }
}
