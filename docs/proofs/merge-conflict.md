# Merge conflict on README.md

Date: 28 December 2026. People: Yahya and Mouad. Pull request: #6.

## Cause

Yahya and Mouad changed the same line of `README.md` (line 4) on two branches.

- Yahya: `## change from yahya` (commit `d2c8932`), merged into `develop` first.
- Mouad: `## change from mouad` (commit `14b5747`) on `docs/readme-conflict-mouad`, a branch that did not have Yahya's change.

Git could not choose between the two lines, so GitHub blocked the merge.

![GitHub reports the conflict](merge-conflict-1-detected.png)

## The conflict

The text between `<<<<<<<` and `=======` is Mouad's version. The text between `=======` and `>>>>>>>` is the version in `develop`.

![Conflict markers in README.md](merge-conflict-2-markers.png)

## Solution

1. Mouad opened the GitHub conflict editor ("Resolve conflicts").
2. He kept both lines and the conflict markers were removed.
3. He clicked "Mark as resolved", then "Commit merge". This made the merge commit `96b8cf9`.

Result:

```
## change from mouad
## change from yahya
```
