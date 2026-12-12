output "account_id" {
  value = local.account_id
}

output "region" {
  value = var.region
}

output "instance_id" {
  value = aws_instance.host.id
}

output "statement_bucket" {
  value = aws_s3_bucket.statements.bucket
}

output "ecr_repositories" {
  value = { for k, r in aws_ecr_repository.images : k => r.repository_url }
}

output "connect" {
  description = "Shell on the host (no SSH, no open ports)."
  value       = "aws ssm start-session --region ${var.region} --target ${aws_instance.host.id}"
}

output "port_forward_web" {
  description = "Reach the app's HTTPS port on the host at https://localhost:8443"
  value       = "aws ssm start-session --region ${var.region} --target ${aws_instance.host.id} --document-name AWS-StartPortForwardingSession --parameters portNumber=443,localPortNumber=8443"
}
