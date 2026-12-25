# Java microservices, tested on Kubernetes before publishing

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

A small shop made of three Java services. The pipeline builds the Docker images, tries the whole shop with Docker Compose and on a temporary Kubernetes cluster, and only then publishes the images.

> The application comes from Daniel Bryant's [oreilly-docker-java-shopping](https://github.com/danielbryantuk/oreilly-docker-java-shopping). The work here is the delivery part, the upgrade to Java 21 and the behaviour when a service fails.

```mermaid
flowchart LR
    visitor([Visitor]) --> shopfront["shopfront :8010<br/>Spring Boot"]
    shopfront -->|required| productcatalogue["productcatalogue :8020<br/>Dropwizard"]
    shopfront -->|optional, with a circuit breaker| stockmanager["stockmanager :8030<br/>Spring Boot, H2 in memory"]
```

## Run it

You need Docker only. Maven and Java run inside the build.

```bash
docker compose up --build
```

Then open http://localhost:8010.

On a local Kubernetes cluster, with [kind](https://kind.sigs.k8s.io):

```bash
docker compose build
kind create cluster --name shop
kind load docker-image --name shop halouani/shopfront:local halouani/productcatalogue:local halouani/stockmanager:local
kubectl apply --kustomize kubernetes
kubectl wait --for=condition=Available deployment --all --timeout=180s
kubectl port-forward service/shopfront 8010:8010
```

## Test it

The Docker build runs 14 tests. With the shop running, try it from the outside, then without its stock service:

```bash
scripts/smoke-test.sh http://localhost:8010
docker compose stop stockmanager
scripts/smoke-test.sh http://localhost:8010 degraded
```

## Pipeline

1. Build the three images. The Maven tests run inside the build.
2. Start the shop with Compose and test it, first complete, then without `stockmanager`.
3. Deploy the same images to a temporary kind cluster and test the shop again.
4. On `master` only: publish these same images to Docker Hub, with the commit SHA as a tag.

It is one job on purpose. Three separate jobs could publish one service while another one is broken.

## Technical choices

| Choice | Reason |
|---|---|
| When `stockmanager` is down, the quantity is "Unknown" | The first version showed 999 items in stock, which was false |
| When `productcatalogue` is down, the shop answers 503 | There is nothing to show, and 503 tells a load balancer that the problem is temporary |
| Every HTTP call has a time limit | One slow service must not block the whole shop |
| Separate readiness and liveness checks | "Not ready" stops the traffic, "not alive" restarts the container |
| Only `shopfront` is open outside the cluster | The two other services are internal |
| Containers run as user 10001, without Linux capabilities | An attacker inside a container gets fewer rights |

The upgrade from Java 8, Spring Boot 1.5 and 2.3 and Dropwizard 1.3 to Java 21, Spring Boot 4.2 and Dropwizard 5 removed all 288 high or critical findings that Trivy reported in the Java libraries of the three images (25 December 2026).

## Limits

- The Kubernetes files were tested on a local one-node kind cluster, not on a cloud cluster.
- The pipeline does not deploy to a server.
- The pipeline does not scan the images. The Trivy scan was made by hand, and each image still has 11 high findings in its base image, which only a new base image can repair.
- The stock data is in memory and starts again at each restart, so `stockmanager` can have one replica only.

## Credits

- Original application: Daniel Bryant.
- Started as a DevOps course project in April 2025.
- The upgrade, the tests and the pipeline were made with the help of Claude. The commits show it.
