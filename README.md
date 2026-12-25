# JobVector

JobVector is a job platform that uses AI to match candidates with job offers. A candidate uploads a CV as a PDF, the app reads it with a language model, and the employer sees each application with a matching score.

![AWS architecture: users reach the app on EKS through Nginx, and GitHub Actions deploys new code](docs/images/aws-overview.png)

## Features

| Candidate | Employer | Admin |
| --- | --- | --- |
| Search and filter job offers | Create, edit and delete job offers | Manage users |
| Upload a CV in PDF format | See applications, best score first | Manage job offers |
| Apply and follow each application | Download CVs and accept or reject applications | |

## How the matching works

1. The candidate uploads a PDF. The backend extracts the text and answers at once; the rest runs in the background.
2. A language model (Ollama) turns the text into structured data: skills, experience, languages and education.
3. The embedding service turns texts into vectors with `all-MiniLM-L6-v2`, so the app can compare their meaning.
4. When the candidate applies, the backend calculates one score for each area and a weighted total:

| Technical skills | Experience | Languages | Soft skills | Education |
| :---: | :---: | :---: | :---: | :---: |
| 40% | 20% | 20% | 10% | 10% |

## Tech stack

| Part | Technology |
| --- | --- |
| Frontend | Next.js 15, React, TypeScript, Tailwind CSS |
| Backend | Java 21, Spring Boot 3, Spring Security (JWT), Spring AI |
| AI | Ollama (`phi3:mini`), Python, Flask, sentence-transformers |
| Database | PostgreSQL 15 |
| Infrastructure | Docker, Kubernetes (Amazon EKS), Terraform, Nginx |
| CI/CD | GitHub Actions, Docker Hub |

## Quick start

You need [Docker](https://docs.docker.com/get-docker/) with Docker Compose.

```bash
git clone https://github.com/kamkoum04/JobVector.git
cd JobVector
cp .env.example .env
```

Open `.env` and set your own `DB_PASSWORD` and `JWT_SECRET`. Then start the app and download the language model:

```bash
docker compose up -d --build
docker compose exec ollama ollama pull phi3:mini
```

Open <http://localhost:3000> and create an account. The first build downloads several gigabytes, so it takes some time.

> [!IMPORTANT]
> On the first start, the backend creates an admin account with a default password. You find it in [`JobVectorApplication.java`](backend/src/main/java/com/example/jobvector/JobVectorApplication.java). Change it before you put the app online.

## Run the tests

```bash
# Backend (Java 21)
cd backend && ./mvnw test

# Frontend (Node.js 20)
cd frontend && npm ci --legacy-peer-deps && npm test
```

## Architecture

- **One entry point:** Nginx sends `/api` and `/auth` to the backend, and everything else to the frontend.
- **Private services:** the application runs in private subnets, and the database has its own subnets.
- **Separate AI services:** the embedding service and Ollama run on their own, so the backend stays small.
- **Infrastructure as code:** Terraform creates the network, the cluster, the database and the Nginx server.

![Kubernetes architecture: frontend, backend, embedding service, Ollama and monitoring](docs/images/kubernetes-overview.png)

Pictures with more detail: [AWS network](docs/images/aws-architecture.png) and [Kubernetes objects](docs/images/kubernetes-architecture.png).

To run JobVector on AWS, read the [deployment guide](docs/deployment.md).

## Project structure

```text
backend/            Spring Boot API
frontend/           Next.js website
embeddingService/   Python service that turns text into vectors
docker/             Nginx settings for Docker Compose
kubernetes/         Kubernetes files and deploy script
terraform/          AWS infrastructure
docs/               Deployment guide and pictures
```

## Author

Hamza Kamkoum: [GitHub](https://github.com/kamkoum04)
