# Security Policy

## Supported versions

Only the latest release gets security fixes. If you are on an older build,
update from the
[Releases](https://github.com/adinugz/noevx/releases) page before reporting.

| Version | Supported |
|---|---|
| Latest release | Yes |
| Older releases | No |
| Beta and dev builds | Best effort |

## Reporting a vulnerability

**Please don't open a public issue or pull request for a security problem.**

Report it privately through GitHub: go to the repository's **Security** tab
and click **Report a vulnerability**. Only the maintainer can see the report.

Please include:

- what the problem is and what an attacker could do with it
- the affected part (Android app or the Listen Together service) and version
- steps to reproduce, or a proof of concept
- anything you know about a fix

noevx is maintained by one person in their spare time, so responses may take
a while. Reporters are credited in the release notes unless they would rather
stay anonymous.

## Scope

In scope:

- the noevx Android app in this repository
- how noevx stores and sends account data (Google sign-in, scrobbling
  services, Listen Together sessions)

Out of scope: vulnerabilities in upstream projects (BitChord, Metrolist,
InnerTubeX and others credited in `NOTICE`) — please report those to the
respective projects, though a heads-up here is welcome if noevx is affected.
