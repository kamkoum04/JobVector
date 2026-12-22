# Deploy JobVector on AWS

This guide creates the AWS infrastructure with Terraform and starts the app on Amazon EKS.

> [!WARNING]
> These resources cost money while they run. Follow [Remove everything](#remove-everything) when you finish.

## What you need

- An AWS account, and the [AWS CLI](https://docs.aws.amazon.com/cli/latest/userguide/getting-started-install.html) signed in to it
- [Terraform](https://developer.hashicorp.com/terraform/install) and [kubectl](https://kubernetes.io/docs/tasks/tools/)
- An S3 bucket for the Terraform state

## 1. Set your values

| File | What to change |
| --- | --- |
| `terraform/backend.tf` | The name and region of your S3 bucket |
| `terraform/main.tf` | `ssh_public_key`: your own key. `ssh_allowed_cidrs`: your own IP address |
| `terraform/terraform.tfvars` | The database user and password (copy `terraform.tfvars.example`) |

## 2. Create the infrastructure

```bash
cd terraform
terraform init
terraform plan
terraform apply
aws eks update-kubeconfig --name job-vector-cluster --region eu-west-3
```

Nginx needs the private addresses of the cluster nodes. List them:

```bash
kubectl get nodes -o wide
```

Put the `INTERNAL-IP` values in `eks_node_ips` in `terraform/main.tf`. Then run `terraform apply` again.

## 3. Set the database address and the secrets

Print the database address:

```bash
terraform output -raw rds_address
```

In `kubernetes/backend/configmap.yaml`, replace `RDS_ENDPOINT` with this address. Then go back to the root folder and create the secret:

```bash
cd ..
kubectl apply -f kubernetes/namespace/
kubectl create secret generic backend-secret \
  --namespace jobvector \
  --from-literal=DB_PASSWORD='your-database-password' \
  --from-literal=JWT_SECRET='your-random-text-of-32-characters-or-more' \
  --from-literal=JWT_EXPIRATION='86400000'
```

`JWT_EXPIRATION` is in milliseconds. `86400000` is 24 hours.

## 4. Start the app

```bash
./kubernetes/deploy.sh
terraform -chdir=terraform output -raw public_url
```

Open the address that the last command prints.

## Automatic deployment

[`ci-cd.yml`](../.github/workflows/ci-cd.yml) builds, tests and deploys the app with GitHub Actions. It runs on each push to `main` and on each pull request. It needs these repository secrets:

- `AWS_ACCESS_KEY_ID`
- `AWS_REGION`
- `AWS_SECRET_ACCESS_KEY`
- `DB_PASSWORD`
- `DOCKER_PASSWORD`
- `DOCKER_USERNAME`
- `JWT_EXPIRATION`
- `JWT_SECRET`

## Monitoring

The backend has health checks at `/actuator/health`. Prometheus and Grafana, shown in the Kubernetes picture, were installed by hand. Their files are not in this repository.

## Problems

| Problem | What to check |
| --- | --- |
| A pod does not start | `kubectl describe pod <pod-name> -n jobvector` |
| The backend stops | `kubectl logs deployment/backend -n jobvector`: check the database address and the secret |
| The site gives a 502 error | `eks_node_ips` in `terraform/main.tf` must match the current nodes |

## Remove everything

```bash
./kubernetes/cleanup.sh
cd terraform
terraform destroy
```
