# Java microservices CI pipeline

A CI pipeline, Docker images, a Compose file and Kubernetes manifests for a small shop made of three services.

> The application code comes from Daniel Bryant's [oreilly-docker-java-shopping](https://github.com/danielbryantuk/oreilly-docker-java-shopping). This repository is about the delivery part: GitHub Actions, Docker and Compose. It started as a DevOps course project in April 2025.

## Services

| Service | Role | Port |
|---|---|---|
| `shopfront` | Web page, calls the two other services | 8010 |
| `productcatalogue` | Product list | 8020 |
| `stockmanager` | Stock levels | 8030 |

## Run it

You need Docker only. Maven and Java run inside the build.

```bash
docker compose up --build
```

Then open http://localhost:8010.

## Pipeline

GitHub Actions builds the three services in parallel.

1. The Docker build runs the Maven tests. A failed test stops the pipeline.
2. A pull request stops here.
3. A push to `master` sends the image to Docker Hub, with the commit SHA as its tag. An older version is then always available.

## Faults found and repaired

| Symptom | Cause | Repair |
|---|---|---|
| The page did not open on port 8010 | Compose sent traffic to port 8080, but the application listens on 8010 | Correct port mapping |
| The images did not build | The base image `openjdk:8-jre` is no longer on Docker Hub | `eclipse-temurin:8-jre` |
| The build failed on a clean copy | The Dockerfile expected a `.jar` file that nobody had built | Multi-stage build |
| Kubernetes would restart `stockmanager` again and again | The liveness probe called `/health`, but this Spring Boot version uses `/actuator/health` | Correct probe path |

## Limits

- The pipeline does not deploy to a server.
- The Kubernetes manifests use the `latest` tag, and were not tested on a cluster after the repair.
