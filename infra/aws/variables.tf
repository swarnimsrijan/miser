# Nothing here is tied to a specific AWS account: the account comes from the
# credentials you run with, everything else is a variable.

variable "region" {
  description = "AWS region, e.g. ap-south-1 (Mumbai)."
  type        = string
}

variable "aws_profile" {
  description = "Named AWS CLI profile to use; null = default credential chain."
  type        = string
  default     = null
}

variable "allowed_account_ids" {
  description = "Safety net: refuse to run unless the credentials belong to one of these accounts. Empty = any."
  type        = list(string)
  default     = []
}

variable "project" {
  type    = string
  default = "miser"
}

variable "environment" {
  description = "dev, staging, prod..."
  type        = string
  default     = "dev"
}

variable "extra_tags" {
  type    = map(string)
  default = {}
}

variable "vpc_cidr" {
  type    = string
  default = "10.42.0.0/16"
}

variable "instance_type" {
  description = "Graviton (arm64) instance. t4g.medium = 2 vCPU / 4 GiB; use t4g.large for the full observability stack."
  type        = string
  default     = "t4g.medium"
}

variable "root_volume_gb" {
  type    = number
  default = 40
}

variable "public_ingress_cidrs" {
  description = "CIDRs allowed to reach 80/443. Empty (default) = no inbound at all; reach the box with SSM port forwarding."
  type        = list(string)
  default     = []
}

variable "statement_bucket_force_destroy" {
  description = "Allow `tofu destroy` to delete a non-empty statement bucket. Keep false outside throwaway dev."
  type        = bool
  default     = false
}

variable "ecr_repositories" {
  description = "Container image repositories to create."
  type        = list(string)
  default     = ["miser-backend", "miser-keycloak", "miser-web"]
}
