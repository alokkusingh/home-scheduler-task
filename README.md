# Home Scheduler Task 
Home Stack Scheduler Task

Scheduled refresh jobs submit `SCHEDULED_ACTIVITY` events to `AUDIT_SERVICE_URL` using `AUDIT_INGEST_API_KEY`. In the checked-in Kubernetes setup, the scheduler is a sidecar in `yaml/home-etl-service.yaml`; its audit key is read from the `audit-secrets` Secret. If deploying it elsewhere, provide the same settings through the runtime environment.

## Build
### Build base Image
GraalVM CE 22.3.0 ARMx64 builder image
   ```shell
   docker buildx build --platform linux/arm64 --build-arg GRAALVM_VERSION=22.3.0 --build-arg JAVA_VERSION=java17 -t alokkusingh/graalvm-ce:22.3.0-java17-arm64 --output=type=docker -f Dockerfile.ol8-java17 .
   ```
   ```shell
   docker push alokkusingh/graalvm-ce:22.3.0-java17-arm64 
   ```
### Build Application image
   ```shell
   docker build --progress=plain -f Dockerfile.native -t alokkusingh/home-scheduler-task:latest -t alokkusingh/home-scheduler-task:1.0.0 .
   ```
   ```shell
   docker push alokkusingh/home-scheduler-task:latest
   ```
   ```shell
   docker push alokkusingh/home-scheduler-task:1.0.0
   ```
   ```shell
   docker run -d -p 8082:8082 --rm --name home-scheduler-task alokkusingh/home-scheduler-task
   ```
### Manual commands - go inside and run binary manually
```shell
docker run -it --entrypoint /bin/bash -p 8082:8082 --rm --name home-scheduler-task alokkusingh/home-scheduler-task
```
```shell
.\home-scheduler-service --java.security.egd=file:/dev/urandom --spring.profiles.active=prod 
```
```shell
docker run -p 8082:8082 --rm --name home-scheduler-task alokkusingh/home-scheduler-task --java.security.egd=file:/dev/urandom --spring.profiles.active=prod
```