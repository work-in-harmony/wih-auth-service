package com.elu.wihauthservice.publisher;

import com.elu.wihauthservice.config.RabbitMQConfig;
import com.elu.wihauthservice.dto.RabbitMqRequestDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class OtpPublisher {

    private RabbitTemplate rabbitTemplate;

    public OtpPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    Logger LOGGER = LoggerFactory.getLogger(OtpPublisher.class);



    public void sendEmail(String email, String otp) {
        RabbitMqRequestDto rabbitMqRequestDto = RabbitMqRequestDto.builder()
                .email(email)
                .otp(otp)
                .build();
        LOGGER.info("Sending email to {} with otp {}", email , otp);

        Map<String, String> map = new HashMap<>();
        map.put("otp", otp);
        map.put("email", email);
        String message = email + "+"  + otp;
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                message);
    }
}
