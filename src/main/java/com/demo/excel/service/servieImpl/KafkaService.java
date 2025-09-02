package com.demo.excel.service.servieImpl;

import com.demo.excel.model.Fault;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaService {
    private final AvroService avroService;
    private final KafkaTemplate<String, GenericRecord> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @KafkaListener(topics = "${kafka.topic.fault-inform.name}", groupId = "${kafka.topic.fault-inform.group-id}")
    public void listenMessageKafka(ConsumerRecord<String, String> message) throws JsonProcessingException {
        Long start = System.currentTimeMillis();
        Map<String, String> headersMap = new HashMap<>();
        message.headers().forEach(header -> {
            headersMap.put(header.key(), new String(header.value(), StandardCharsets.UTF_8));
            log.info("Key: {} - Value: {}", header.key(), new String(header.value(), StandardCharsets.UTF_8));
        });
        JsonElement bodyElement = JsonParser.parseString(message.value());
        pushAlarmKafka(handleBeforePush(String.valueOf(bodyElement.getAsJsonObject()), headersMap));
        Long end = System.currentTimeMillis();
        log.info("Time processing handle 1 message: {}", (end - start));
    }

    private Fault handleBeforePush(String body, Map<String, String> header) throws JsonProcessingException {
        Fault fault = objectMapper.readValue(body, Fault.class);
        fault.addInfo();
        return fault;
    }

    private void pushAlarmKafka(Fault fault){
        log.info("Push alarm to kafka. Done !");
        kafkaTemplate.send("fault", String.valueOf(fault.getNeId()), avroService.convertAlarm(fault));
        // Pre config rule
    }

    private void pushEventKafka(Fault fault){
        log.info("Push event to kafka. Done !");
        kafkaTemplate.send("notification", "", avroService.convertAlarm(fault));
        // Pre config rule
    }
}
