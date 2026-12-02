# Git workflow (rubric items 10 and 11 = 25 marks)

The markers want **frequent, meaningful commits from every member, branching, merges and clear messages**.
Nobody can fake history afterwards - so work like this from today.

## Branch model
```
main            <- always runs; only merged via Pull Request
 +-- develop    <- integration branch (optional but recommended)
      +-- feature/<area>-<member>
```
1. `git checkout -b feature/hero-banner-thabo develop`
2. commit small and often (at least every working step)
3. `git push -u origin feature/hero-banner-thabo` -> open a Pull Request -> **another member reviews** -> merge (no fast-forward: `--no-ff`, so the merge shows in history)
4. delete the branch after merging

## Suggested split for 5 members (adjust to your group size)
| Member | Area | Main files | Suggested branches |
|---|---|---|---|
| A - Project lead / architecture | project setup, MVC skeleton, models, CSV loader, tests | `model/*`, `AppController`, `pom.xml`, `CatalogRequirementsTest` | `feature/mvc-skeleton`, `feature/catalog-csv`, `test/requirements` |
| B - Home UI | nav bar, hero banner, home layout, search | `NavBar`, `HeroBanner`, `HomeView`, `HomeController` | `feature/navbar`, `feature/hero`, `feature/search` |
| C - Rows & cards | category rows, 5-card track, hover effect, thumbnails | `CategoryRowView`, `CardTrack`, `MovieCardView`, `ThumbnailView` | `feature/card-hover`, `feature/card-track`, `feature/thumbnails` |
| D - Player | YouTube embedding, play/pause, seek, volume, fullscreen, errors | `PlayerController`, `PlayerView`, `VideoStage`, `PlayerServer`, `player.html` | `feature/youtube-player`, `feature/player-controls`, `feature/player-errors` |
| E - Look & feel | theme, splash, loading animation, custom buttons, sound | `Theme`, `SplashView`, `LoadingAnimation`, `CustomButton`, `SoundSynth`, `SoundManager` | `feature/theme`, `feature/loading-animation`, `feature/sound-effects` |

Everyone also writes at least one **docs** commit (README section / defence notes) and reviews at least one other member's PR.

## Commit message format
`<type>(<area>): <what and why in one line>` - types: `feat`, `fix`, `style`, `refactor`, `docs`, `test`, `chore`.

Examples
```
feat(card): add red ribbon outline and glow on hover
fix(track): stop hovered edge card being clipped by the 5-card window
feat(player): poll YouTube state every 250 ms into PlayerModel
style(theme): derive ribbon gradient from logo colours
docs(readme): explain how the local player server avoids YouTube error 153
test(catalog): assert every category has at least 8 movies
```
Avoid: `update`, `fix stuff`, `final`, `asdf`, one giant commit named "everything".

## Suggested timeline (weeks 12-15)
| Week | Goal | Merge target |
|---|---|---|
| 12 | skeleton + models + CSV (A), theme + custom button (E), nav bar (B) | `develop` |
| 13 | cards, hover, 5-card track (C), YouTube player basics (D), hero (B), loading animation (E) | `develop` |
| 14 | player controls + errors (D), sounds (E), search (B), polish, `--verify` the links | `develop` |
| 15 | bug-fix freeze, README, defence rehearsal, merge `develop` -> `main`, tag `v1.0` | `main` |

## Useful commands
```bash
git log --oneline --graph --decorate --all     # show this in the presentation
git shortlog -sn                               # commits per member
git merge --no-ff feature/x                    # keep a visible merge commit
git tag v1.0 && git push --tags
```
Each member must set their own identity: `git config user.name "Full Name"` and `git config user.email "..."`
so the history shows who did what. Never commit on someone else's behalf.
