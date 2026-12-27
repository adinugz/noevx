# Contributing to noevx

Thank you for your interest in noevx, a small-circle Android music player
forked from BitChord (see `NOTICE` for full credits).

## Before you start

- Substantial features, refactors, or UI redesigns should be discussed first.
  Open an issue on GitHub to outline your proposal.
- Straightforward bug fixes, documentation improvements, or minor corrections
  can be submitted directly as a pull request.

## Pull requests

- Base your work on the latest `main`.
- Fork the repository and create a descriptive branch
  (e.g. `fix/streaming-buffer`, `docs/translation-guide`).
- Keep pull requests focused on a single change or bug fix. Avoid mixing
  unrelated refactors, cosmetic tweaks, or mass reformatting with functional
  changes.
- Provide a clear description of what changed and why.
- Include relevant testing and validation details.
- Address review feedback promptly and keep discussions focused on technical
  merits.

## Source snapshot

This repository is a text source snapshot: binary assets (fonts, images,
native libraries, the Gradle wrapper jar) are held back, as described in
`docs/ASSETS-HELD.md`. A fresh clone therefore does not build as-is. Issues
and pull requests are still welcome; mention in your PR which parts you were
able to compile or test locally.

## Code style

Match the surrounding code. Prefer small, focused changes over sweeping
rewrites, and keep user-facing text in the string resources so translations
stay possible.
