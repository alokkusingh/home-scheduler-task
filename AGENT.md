# Agent Guide

## Scope
- This is a Java 17 Spring Boot scheduler using Quartz, with standard and GraalVM-native container build options.
- Job definitions and runtime configuration are part of the service's operational behavior.

## Development
- Build and test with `./mvnw clean package` and `./mvnw test` from this directory.
- Keep scheduled jobs safe to retry and avoid duplicate side effects; add tests for scheduling and job behavior when changing it.
- Do not trigger scheduled jobs against production systems or publish container images unless explicitly requested.
- Check the selected Dockerfile and Maven `native` profile before changing native-image behavior.