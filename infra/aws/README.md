# AWS infrastructure (OpenTofu, any account)

Creates one private dev/prod host for the Docker Compose stack in `deploy/`, plus
a private S3 bucket for statement files and ECR repositories for the images.
Nothing names a specific AWS account: the account comes from the credentials
you run with. The region and everything else are variables.

| Resource | Notes |
|---|---|
| VPC with one public subnet and an internet gateway | Outbound only. No NAT gateway, to save cost. |
| Security group | **No inbound rules** unless you set `public_ingress_cidrs` |
| EC2 `t4g.medium` (arm64, Amazon Linux 2023) | IMDSv2 only, encrypted gp3 disk, Docker and compose installed on first boot |
| IAM role | SSM Session Manager, read/write on the statement bucket only, pull from this project's ECR only |
| S3 statement bucket | All four Block Public Access settings, owner-enforced, SSE-S3, versioning, TLS-only policy |
| ECR `miser/<env>/{miser-backend,miser-keycloak,miser-web}` | Scan on push, immutable tags (except `latest`), keeps the last 20 images |

Access is through **SSM Session Manager**: no SSH keys and no open ports.

## Use

```sh
brew install opentofu && brew install --cask session-manager-plugin
cd infra/aws
cp terraform.tfvars.example terraform.tfvars   # set region; optionally pin allowed_account_ids
tofu init
tofu plan          # read-only: shows what would be created
tofu apply         # creates it (asks for confirmation)
tofu output        # instance id, bucket, ECR URLs, connect / port-forward commands
```

Shell on the host: `$(tofu output -raw connect)`.
App on your machine: `$(tofu output -raw port_forward_web)`, then open https://localhost:8443.

Stop the instance when you're not using it (`aws ec2 stop-instances --instance-ids ...`).
Remove everything with `tofu destroy`. The statement bucket must be empty unless you set
`statement_bucket_force_destroy = true`.

## Rough cost (on-demand, running 24/7)

EC2 `t4g.medium` about $20–30/month, a 40 GB gp3 disk about $3–4, the public IPv4 address
about $3.6. S3 and ECR cost cents at dev volumes. Stopping the instance removes the EC2 cost;
the disk is still billed.

## Notes

- **Dev accounts:** use synthetic data only. Don't put real bank statements in a dev/sandbox
  account.
- **Going public** means setting `public_ingress_cidrs` (e.g. `["0.0.0.0/0"]` for 80/443) together
  with `PUBLIC_BIND=0.0.0.0` in `deploy/.env.prod`. Treat that as a deliberate production decision.
- `allowed_account_ids` makes `tofu` refuse to run against any other account by mistake.
- State is local by default. For a team or CI, use the S3 backend (`backend.hcl.example`).
