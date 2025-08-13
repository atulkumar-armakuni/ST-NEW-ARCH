#!/bin/bash
set -e

JAR_NAME="flink-mongodb-job-1.0.0.jar"
JOB_PATH="target/${JAR_NAME}"
JOBMANAGER_CONTAINER="flink-jobmanager"

echo "🚀 Starting Flink + MongoDB environment..."
docker compose up -d

echo "🛠 Building Maven project..."
mvn clean package

if [ ! -f "${JOB_PATH}" ]; then
    echo "❌ Build failed: ${JOB_PATH} not found."
    exit 1
fi

echo "📂 Copying JAR to JobManager container..."
docker cp "${JOB_PATH}" "${JOBMANAGER_CONTAINER}:/job.jar"

echo "🏃 Submitting job"
