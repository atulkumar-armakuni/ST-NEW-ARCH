package com.rhyno;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.sink.RichSinkFunction;
import org.bson.Document;

public class MongoSink extends RichSinkFunction<Event> {

    private transient MongoClient mongoClient;
    private String uri;
    private String dbName;
    private String collectionName;
    private transient MongoCollection<Document> collection;

    public MongoSink(String uri, String dbName, String collectionName) {
        this.uri = uri;
        this.dbName = dbName;
        this.collectionName = collectionName;
    }

    @Override
    public void open(Configuration parameters) throws Exception {
        mongoClient = new MongoClient(new MongoClientURI(uri));
        MongoDatabase database = mongoClient.getDatabase(dbName);
        collection = database.getCollection(collectionName);
    }

    @Override
    public void invoke(Event event, Context context) {
        Document doc = new Document()
                .append("id", event.id)
                .append("timestamp", event.timestamp)
                .append("message", event.message);
        collection.insertOne(doc);
    }

    @Override
    public void close() throws Exception {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
}
