package com.example.consumer;

import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;

import java.time.Duration;
import java.util.Arrays;
import java.util.Properties;

@Slf4j
public class AvroOrdersUsersConsumer {
    public static void main(String[] args) {
        String bootstrapServers = "kafka-0:9092,kafka-1:9092,kafka-2:9092";
        String schemaRegistryUrl = "http://schema-registry:8081";
        String groupId = "orders-users-avro-consumer";
        String[] topics = {"users.public.orders", "users.public.users"};

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class.getName());
        props.put("schema.registry.url", schemaRegistryUrl);
        props.put("specific.avro.reader", "false");
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

        try (KafkaConsumer<GenericRecord, GenericRecord> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(Arrays.asList(topics));

            while (true) {
                ConsumerRecords<GenericRecord, GenericRecord> records = consumer.poll(Duration.ofMillis(1000));
                for (ConsumerRecord<GenericRecord, GenericRecord> record : records) {
                    GenericRecord value = record.value();

                    if ("users.public.orders".equals(record.topic())) {
                        log.info("Order: id={}, user_id={}, product={}, qty={}, date={}",
                                value.get("id"), value.get("user_id"), value.get("product_name"),
                                value.get("quantity"), value.get("order_date"));
                    } else if ("users.public.users".equals(record.topic())) {
                        log.info("User: id={}, name={}, updated={}, info={}",
                                value.get("id"), value.get("name"),
                                value.get("updated_at"), value.get("private_info"));
                    }
                }
            }
        }
    }
}