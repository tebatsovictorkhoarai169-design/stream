# STREAM - Movie / Video Streaming Demo App

**B/DIIM3110 Interactive Multimedia - Group Assignment (40%)** - JavaFX 21, MVC, Maven.
A Netflix-style trailer browser whose entire look is derived from the STREAM logo
(red ribbon wrapped around a film-strip play button, italic wide wordmark, near-black stage).

![home](docs/screenshots/2_home_hover.png)

## 1. Run it

Requirements: **JDK 21**, internet connection (trailers + thumbnails stream from YouTube).

```bash
./mvnw clean javafx:run          # Windows: mvnw.cmd clean javafx:run
```

IntelliJ: open the folder as a Maven project, run `com.example.groupassignment.Launcher`.

**First thing to do on your machine - check the trailer links:**
IntelliJ -> Run -> Edit Configurations -> *Program arguments* = `--verify` -> run `Launcher`.
It asks YouTube about all 40 ids in `movies.csv` and prints `OK / NOT FOUND / NOT EMBEDDABLE`.
Replace any bad id directly in `src/main/resources/assets/data/movies.csv` (no Java change needed).
> The ids were written from memory without internet access in the build environment, so treat this step as mandatory.

## 2. Requirement checklist (maps 1:1 to the brief and rubric)

| Requirement | Where it is implemented |
|---|---|
| >= 3 categories, >= 8 videos each | 5 genres x 8 = 40 trailers in `assets/data/movies.csv`; enforced by `CatalogRequirementsTest` |
| Labelled, clearly visible categories | `CategoryRowView` (red ribbon marker + wide italic title + count) and nav-bar links that scroll to each row |
| Thumbnail + title per video | `MovieCardView` (picture, title, year/rating/runtime) |
| Hover effect | `MovieCardView`: grow + float, red ribbon outline + glow, play badge, rating/runtime reveal, film perforations, light sweep |
| Only 5 thumbnails visible, scroll for the rest | `CardTrack` (exactly `VISIBLE = 5`, eased paging by arrows, drag, horizontal wheel / trackpad) |
| Click -> trailer from YouTube, no video files in project | `PlayerController` + `PlayerServer` + `assets/player.html` (YouTube IFrame Player in a `WebView`) |
| Play / pause | custom play-pause icon, click on video, `Space` / `K` |
| Custom loading animation | `LoadingAnimation` (rotating film-reel ring, pulsing play glyph, animated caption, ribbon bar, scrolling film strips) |
| No `Button` class | `CustomButton`, `IconButton`, `ProgressSlider`, nav items, arrows - all built from `StackPane`/`Label`/shapes |
| Sound effects | `SoundSynth` generates 8 original effects in code; `SoundManager` plays them (hover, click, swoosh, scroll, play, pause, error, intro) |
| MVC | see section 3 |

Extras: animated splash, rotating featured hero banner, live search, "Up next" list, seek bar + volume + 10 s skip,
full-screen cinema mode, keyboard shortcuts (`Space` play/pause, `<-`/`->` seek 10 s, `M` mute, `F` full screen, `Esc` back),
error panel with *Try again* / *Watch on YouTube*, global mute switch.

## 3. MVC architecture

```
                    +-------------------+
   user input  --->  |   CONTROLLERS      |  decide what happens
 (clicks, keys)      |  AppController     |
                    |  HomeController    |
                    |  PlayerController  |
                    +----+---------+-----+
        updates          |         ^            reads state / fires UiEvents
        properties       v         |
                    +----------+  |  observe   +-------------------+
                    |  MODEL    |--+---------->|       VIEWS        |
                    |  AppModel |   (JavaFX    |  HomeView, NavBar  |
                    |  PlayerModel| properties) |  HeroBanner, rows  |
                    |  MovieCatalog|            |  PlayerView, Splash|
                    +----------+              +-------------------+
```

* **Model** (`model/`) - pure data + observable state, no UI imports: `Movie`, `Category`, `MovieCatalog`,
  `MovieRepository` (reads the CSV), `AppModel` (screen, mute, search text, hero index), `PlayerModel` (status, time, volume...).
* **View** (`view/`) - builds the scene graph and *observes* the model. It never changes model data on its own and
  never plays sounds; it reports user actions through callbacks / `MovieActionListener`, and fires `UiEvent`s
  (HOVER, CLICK, SWOOSH, SCROLL) that bubble up the scene graph.
* **Controller** (`controller/`) - `AppController` (scene, screen switching, UiEvent -> sound mapping),
  `HomeController` (nav, search debounce, hero timer, opens movies), `PlayerController` (YouTube bridge, polling, commands, shortcuts).
* **service/** - infrastructure used by controllers: `SoundManager`, `SoundSynth`, `PlayerServer`, `TrailerVerifier`.
* **util/** - `Theme` (design tokens), `Icon` (vector icons), `Assets`, `TimeFormat`.

### How the YouTube trailer plays inside the app
1. `PlayerServer` starts a tiny HTTP server on `127.0.0.1:<random port>` that serves **one** page, `player.html`.
   (YouTube refuses embeds without a real origin/referrer - error 153 - so the WebView must not load raw HTML.)
2. The page loads YouTube's IFrame Player API with `controls=0`, so only *our* controls are visible.
3. A transparent layer above the WebView swallows clicks, so users can't click through to YouTube's own UI.
4. Java -> page: `engine.executeScript("streamPause()")` etc. Page -> Java: every 250 ms `PlayerController` calls
   `streamState()` which returns `ready|state|time|duration|volume|muted|error`, and copies it into `PlayerModel`.
5. The view reacts to the model: loading animation while `LOADING` (min. 1.6 s so it is always seen), pause/play icon,
   seek bar, error panel on `ERROR`.

## 4. Design language (derived from the logo)

| Logo element | Used for |
|---|---|
| Red ribbon gradient `#FF3B3B -> #E00F0F -> #8F0A0A` | primary buttons, progress/seek fill, card outline, active nav underline, page dots, scrollbar |
| Film-strip perforations on the play icon | card hover perforations, splash/loading film strips, dashed reel ring in the loader, thumbnail corner radius |
| Rounded play triangle | play badge, loader glyph, favicon, big play/pause flash |
| Wide italic wordmark | headings use *Russo One* (SIL OFL, bundled) with a slant transform |
| Near-black stage + white | background `#0A0A0C`, text `#F7F7F8`, muted `#9B9BA6` |

Typography: Russo One for display text, the platform UI font for body text. Icons: Material icon paths (Apache-2.0).

## 5. Project structure

```
src/main/java/com/example/groupassignment
  Launcher.java  StreamApp.java
  model/       Movie Category MovieCatalog MovieRepository AppModel PlayerModel Screen PlaybackStatus
  view/        AppView SplashView HomeView NavBar HeroBanner CategoryRowView CardTrack MovieCardView
               PlayerView VideoStage LoadingAnimation CustomButton IconButton ProgressSlider FilmStrip
               ThumbnailView ThumbnailLoader PosterView RelatedItemView UiEvent MovieActionListener
  controller/  AppController HomeController PlayerController Navigator
  service/     SoundManager SoundSynth PlayerServer TrailerVerifier
  util/        Theme Icon Assets TimeFormat
src/main/resources/assets
  data/movies.csv   player.html   stream.css   logo.png   icon.png   fonts/   thumbs/
src/test/java/.../CatalogRequirementsTest.java
docs/            GIT_WORKFLOW.md  DEFENCE_GUIDE.md  screenshots/
```

## 6. Customising

* **Add / change a movie:** edit `assets/data/movies.csv` (`category|title|year|rating|minutes|youtubeId|featured|synopsis`).
  A new category name creates a new row automatically; `featured=true` puts it in the hero rotation.
* **Local thumbnails (optional):** drop `<youtubeId>.jpg` into `assets/thumbs/`; it is preferred over the YouTube image.
  If neither loads (offline) a generated poster is shown, so the layout never breaks.
* **Colours / fonts:** `util/Theme.java`.

## 7. Troubleshooting

| Symptom | Fix |
|---|---|
| "Trailer unavailable - could not reach YouTube" | no internet, or a firewall blocks `youtube.com`; use *Try again* |
| "not allowed to be played inside other apps" (error 101/150) | that trailer has embedding disabled: swap its id (use `--verify`) |
| Error 153 / blank player | start with `-Dstream.userAgent="<a current Chrome user-agent>"`; make sure the app was started through Maven/IntelliJ so the local page server works |
| No sound | machine has no audio device, or the speaker icon (top right) is muted |
| `javafx.web` / `jdk.httpserver` not found | run with a full JDK 21 (not a stripped JRE) |

## 8. Credits
Logo: team STREAM logo. Display font: Russo One (SIL Open Font License, `assets/fonts/OFL.txt`).
Icons: Google Material icons (Apache License 2.0). Trailers/thumbnails: YouTube (embedded via the official IFrame API; nothing is downloaded or stored).
