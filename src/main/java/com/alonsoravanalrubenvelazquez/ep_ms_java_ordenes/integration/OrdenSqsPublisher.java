package com.alonsoravanalrubenvelazquez.ep_ms_java_ordenes.integration;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.Map;

@Service
public class OrdenSqsPublisher {

    private final SqsClient sqs;
    private final String queueUrl;
    private final ObjectMapper mapper;

    public OrdenSqsPublisher(
            SqsClient sqs,
            ObjectMapper mapper,
            @Value("${ordenes.sqs.queue.url}") String queueUrl) {

        this.sqs = sqs;
        this.mapper = mapper;
        this.queueUrl = queueUrl;
    }

    public String publicar(Map<String, Object> evento) {
        try {
            String json = mapper.writeValueAsString(evento);

            return sqs.sendMessage(
                    SendMessageRequest.builder()
                            .queueUrl(queueUrl)
                            .messageBody(json)
                            .build()
            ).messageId();

        } catch (JacksonException e) {
            throw new IllegalArgumentException(
                    "No se pudo convertir el evento de orden a JSON", e
            );
        }
    }
}