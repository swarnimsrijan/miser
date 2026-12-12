terraform {
  required_version = ">= 1.8"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }

  # State is local by default (terraform.tfstate, gitignored). For a team or CI,
  # use an S3 backend in whichever account you deploy to:
  #   tofu init -backend-config=backend.hcl   (see backend.hcl.example)
}

provider "aws" {
  region  = var.region
  profile = var.aws_profile

  default_tags {
    tags = merge({
      Project     = var.project
      Environment = var.environment
      ManagedBy   = "opentofu"
    }, var.extra_tags)
  }
}
