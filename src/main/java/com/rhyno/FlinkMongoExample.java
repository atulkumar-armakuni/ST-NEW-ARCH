package com.rhyno;

import org.apache.flink.api.common.functions.MapFunction;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

import java.util.UUID;

public class FlinkMongoExample {
    public static void main(String[] args) throws Exception {
        // Create the execution environment
        final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        // Enable checkpointing for fault tolerance (optional but recommended)
        env.enableCheckpointing(5000);  // checkpoint every 5 seconds

        // Create a stream of synthetic Event data
        DataStream<Event> stream = env
                .fromSequence(1, 1000)
                .map(new MapFunction<Long, Event>() {
                    @Override
                    public Event map(Long value) {
                        return new Event(
                                UUID.randomUUID().toString(),
                                System.currentTimeMillis(),
                                "Event number " + value
                        );
                    }
                });

        // Add Sink to write events to MongoDB
        stream.addSink(new MongoSink(
                "mongodb://user:password@flink-mongodb:27017/admin",
                "mydb",
                "events"
        ));

        // Execute the Flink streaming job
        env.execute("Flink MongoDB Data Generator");
    }
}
