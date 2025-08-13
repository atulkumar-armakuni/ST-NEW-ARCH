```markdown
# Flink MongoDB Data Generator

This project contains an **Apache Flink** streaming job that generates synthetic event data and writes it into a **MongoDB** collection.

## Project Structure

```
flink-mongodb-job/

├── pom.xml        

└── src

    └── main

        └── java
        
            └── com
            
                └── rhyno
                
                    └── flinkmongo
                    
                        ├── Event.java
                        
                        ├── MongoSink.java
                        
                        └── FlinkMongoExample.java
```

## Features

- Generates a sequence of event messages with UUID, timestamp, and a simple string.
- Writes events into MongoDB via a **custom Flink sink**.
- Packaged into a fat/uber JAR using the Maven Shade plugin so it can be submitted directly to a Flink cluster.

## Prerequisites

- **Java** 8 or newer
- **Maven** (3.6+ recommended)
- **Apache Flink** cluster running (local or in Docker)
- **MongoDB** instance (local or in Docker)

> In your Docker Compose setup, MongoDB should be accessible at:
```
mongodb://user:password@mongodb:27017/admin
```
(`mongodb` = service name in Docker network)

## Build

From the project root:

```
mvn clean package
```

This will create a fat JAR in `target/`, for example:
```
target/flink-mongodb-job-1.0.0.jar
```

## Run the Job

### Option 1 — Submit to Dockerized Flink

If your JobManager is accessible from the host (port 8081 open):

```
flink run -m localhost:8081 target/flink-mongodb-job-1.0.0.jar
```

- Replace `localhost:8081` if your JobManager runs elsewhere.
- The job will start generating data and inserting into MongoDB.

### Option 2 — From inside the JobManager container

If using Docker Compose, first copy the JAR into the JobManager container:

```
docker cp target/flink-mongodb-job-1.0.0.jar flink-jobmanager:/job.jar
```

Then execute:

```
docker exec -it flink-jobmanager flink run /job.jar
```

## Verify in MongoDB

Connect to MongoDB (e.g., via Compass):

- **Connection String:**
  ```
  mongodb://user:password@localhost:27017/admin
  ```
- Database: `mydb`
- Collection: `events`

You should see documents similar to:

```
{
  "_id": { "$oid": "66db93b2e4b0f61e12345abc" },
  "id": "8e3e6f42-a5c6-4b90-8b88-ffb1a1c4aabc",
  "timestamp": 1691520000000,
  "message": "Event number 42"
}
```

## Stopping / Cleaning Up

To stop all containers:
```
docker stop $(docker ps -q)
```

To remove them:
```
docker rm $(docker ps -a -q)
```

---

## Notes

- Change the MongoDB URI in `FlinkMongoExample.java` if your Mongo instance has different credentials/host.
- You can scale TaskManagers for more throughput:
```
docker-compose up -d --scale taskmanager=3
```
- For production, consider batching writes, using async sinks, retry logic, and connection pooling.

---

## License

This example is provided for educational purposes. Use at your own risk.
```
