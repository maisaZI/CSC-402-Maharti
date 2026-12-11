# GitHub Contributions Audit — FinalForm Section 7

- **Extracted:** 2026-12-11 18:30 (Asia/Riyadh), via GitHub REST API (`/pulls`, `/issues`, `/contributors`) and `git log` on a full clone.
- **Scope:** all branches of `maisaZI/CSC-402-Maharti` (main, app, final, final-login, Imhno-final, milestone-2, M2-*, feature/*).
- **Status:** ⚠️ **Snapshot before `v1.0-final`.** Week 15 PRs (#22, #23) are still open. Re-extract after the release tag.

## Counting rules
- **Commits:** non-merge commits, each SHA counted once across all branches, attributed by commit author. Merge commits excluded (1 merge commit exists, by maisaZI).
- **PRs merged:** only PRs with `merged_at` set. Open PRs and PRs closed without merge are listed separately and **not counted**.
- **Issues closed:** Issues assigned to the member that are now closed. All 7 closed Issues were closed by `maisaZI` on 2026-11-14; the closer is shown, not assumed to be the assignee.
- The GitHub *Contributors* tab counts only the default branch (`main`), so its numbers are lower; both are shown.

## Summary table

| # | Member | GitHub | Commits (all branches) | Commits on `main` (Contributors tab) | Commits on `final` | PRs merged | PRs open (not counted) | Issues closed (assigned) |
|---|---|---|---|---|---|---|---|---|
| 1 | Haya Alamri | `Imhno` | 5 | 0 | 2 | 1 (#10) | #22 | 1 (#7) |
| 2 | Lyan Alzahrani | `lyanAlzahrani` | 6 | 5 | 6 | 0 | #11 | 1 (#2) |
| 3 | Monera Alhajri | `monera-alhajri-iau` | 7 | 3 | 5 | 0 | #8 | 1 (#4) |
| 4 | Maisa Ziyad Alzahrani | `maisaZI` | 108 | 55 | 60 | 0 | #9 | 1 (#6) |
| 5 | Lena Alghamdi | `lenaalgh` | 4 | 2 | 4 | 0 | #12, #23 | 1 (#3) |
| 6 | Samar Alasmakh | `SmrSet` | 5 | 1 | 5 | 0 | #14 | 1 (#1) |
| 7 | Reyouf Alshehri | `reyouf-880` | 2 | 1 | 2 | 0 | #13 | 1 (#5) |

Totals: 137 non-merge commits; 9 PRs (1 merged, 8 open, 0 closed without merge); 14 Issues (7 closed: #1–#7; 7 open: #15–#21). Numbers #8–#14 and #22–#23 are PRs.

## Evidence per member

| Member | Commits | Pull Requests | Issues |
|---|---|---|---|
| Haya (`Imhno`) | [commits](https://github.com/maisaZI/CSC-402-Maharti/commits?author=Imhno) — e.g. c8ce7aa Exchange Skills & Session Scheduling screens; f3da475 Exchange and Session Room code | [#10 merged](https://github.com/maisaZI/CSC-402-Maharti/pull/10), [#22 open](https://github.com/maisaZI/CSC-402-Maharti/pull/22) | [#7](https://github.com/maisaZI/CSC-402-Maharti/issues/7), open [#17](https://github.com/maisaZI/CSC-402-Maharti/issues/17) |
| Lyan (`lyanAlzahrani`) | [commits](https://github.com/maisaZI/CSC-402-Maharti/commits?author=lyanAlzahrani) — README updates; uploads dbd3f04, 2e245a8 | [#11 open](https://github.com/maisaZI/CSC-402-Maharti/pull/11) | [#2](https://github.com/maisaZI/CSC-402-Maharti/issues/2), open [#18](https://github.com/maisaZI/CSC-402-Maharti/issues/18) |
| Monera (`monera-alhajri-iau`) | [commits](https://github.com/maisaZI/CSC-402-Maharti/commits?author=monera-alhajri-iau) — uploads incl. d0b258a (2026-12-11, `final-login`) | [#8 open](https://github.com/maisaZI/CSC-402-Maharti/pull/8) | [#4](https://github.com/maisaZI/CSC-402-Maharti/issues/4), open [#20](https://github.com/maisaZI/CSC-402-Maharti/issues/20) |
| Maisa (`maisaZI`) | [commits](https://github.com/maisaZI/CSC-402-Maharti/commits?author=maisaZI) — repo structure, docs, README, Issues | [#9 open](https://github.com/maisaZI/CSC-402-Maharti/pull/9) | [#6](https://github.com/maisaZI/CSC-402-Maharti/issues/6), open [#15](https://github.com/maisaZI/CSC-402-Maharti/issues/15) |
| Lena (`lenaalgh`) | [commits](https://github.com/maisaZI/CSC-402-Maharti/commits?author=lenaalgh) — 01f6e99 Home and Build Profile screens | [#12 open](https://github.com/maisaZI/CSC-402-Maharti/pull/12), [#23 open](https://github.com/maisaZI/CSC-402-Maharti/pull/23) | [#3](https://github.com/maisaZI/CSC-402-Maharti/issues/3), open [#19](https://github.com/maisaZI/CSC-402-Maharti/issues/19) |
| Samar (`SmrSet`) | [commits](https://github.com/maisaZI/CSC-402-Maharti/commits?author=SmrSet) — 5e59ccf My Exchanges; 5dde52c Sender Profile; 80f0755 integrated Android project | [#14 open](https://github.com/maisaZI/CSC-402-Maharti/pull/14) | [#1](https://github.com/maisaZI/CSC-402-Maharti/issues/1), open [#16](https://github.com/maisaZI/CSC-402-Maharti/issues/16) |
| Reyouf (`reyouf-880`) | [commits](https://github.com/maisaZI/CSC-402-Maharti/commits?author=reyouf-880) — dec826c screen mapping; 11b2d43 upload | [#13 open](https://github.com/maisaZI/CSC-402-Maharti/pull/13) | [#5](https://github.com/maisaZI/CSC-402-Maharti/issues/5), open [#21](https://github.com/maisaZI/CSC-402-Maharti/issues/21) |

## Findings to resolve before submission
1. Only 1 PR has ever been merged; Week 15 work (#22 Haya, #23 Lena) is still open. F9 expects merging via PRs.
2. All M3 Stage 2 Issues (#15–#21) are still open.
3. Samar's commit email (`smr4essa@gmail.com`) should be confirmed as linked to `SmrSet`, otherwise commits may not count on her profile.
4. Commits made after this snapshot (including the commits that created this folder) are not counted above.
5. Several commits are titled "Add files via upload"; the content is not described in the message (not a counting problem, noted for Section 7 descriptions).
