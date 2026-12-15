# miser

Read `personal_development_handover.md` before making changes. It covers identity, PR
conventions, running, testing, adding code, security conventions and the backlog.

Non-negotiables:
- Personal project: commit and open PRs only as `swarnimsrijan <1142srijan2002@gmail.com>` via the
  `github-personal` SSH alias and the `swarnimsrijan` gh account. Set `git config user.email` per
  repo, because the global email is the employer one. No employer systems.
- One PR per feature, based on `main`, titled `feat(<name>): <one line>` or `fix(<name>): <one line>`.
- Public repo: no secrets, real statements or account ids in commits.
- Private by default (127.0.0.1, no new published ports). Ask before cloud changes (`tofu apply`),
  data deletion or force-pushes.
- Verify (tests, build, live check) before claiming something works. State what wasn't verified.
