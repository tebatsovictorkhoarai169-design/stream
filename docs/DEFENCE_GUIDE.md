# Defence guide (rubric item 11 - 15 marks)

Every member must be able to explain the **whole** architecture and **their** part in detail.
Practise answering these out loud, with the code open.

## 30-second pitch
"STREAM is a JavaFX movie-trailer browser built with MVC. The Model holds the catalogue and the player state as
observable properties, the Views are built entirely from custom nodes - no javafx Button - and the Controllers translate
input into model changes. Trailers are streamed from YouTube inside a WebView, controlled from Java through JavaScript."

## Likely questions and where the answer is
| Question | Short answer | File |
|---|---|---|
| Where is MVC in your project? | model = data + properties, views observe and draw, controllers handle input | `model/`, `view/`, `controller/` |
| How does the View talk to the Controller without knowing it? | callbacks (`setOnPlay...`), `MovieActionListener`, bubbling `UiEvent` | `PlayerView`, `UiEvent`, `AppController.start` |
| How do you play YouTube inside JavaFX? | `WebView` loads our local page with the IFrame Player API | `PlayerServer`, `player.html`, `PlayerController` |
| Why a local HTTP server? | YouTube rejects embeds with no referrer/origin (error 153); loopback page gives a valid origin | `PlayerServer` |
| How do play/pause/seek work? | Java calls JS functions via `WebEngine.executeScript`; state is polled every 250 ms into `PlayerModel` | `PlayerController.poll` |
| How did you avoid `Button`? | `CustomButton` = `StackPane` + `Label`/`Icon`, own hover/press animation and click detection | `CustomButton`, `IconButton` |
| How does the hover effect work? | one animated number `hover` 0->1 drives scale, outline, glow, overlay, perforations; shine is a separate sweep | `MovieCardView.apply` |
| How do you show exactly 5 cards? | card width = (rowWidth - 4*gap)/5, `CardTrack` clips to 5 and slides the strip by pages | `HomeView`, `CardTrack` |
| What is your custom loading animation? | film-reel ring (dashed stroke) rotating, counter-ring, pulsing glow triangle, animated dots, ribbon bar, scrolling film strips | `LoadingAnimation` |
| Where do sounds come from? | synthesised in code (sine/noise/envelopes) -> WAV -> `AudioClip`; no audio files | `SoundSynth`, `SoundManager` |
| What if a trailer is removed or you are offline? | player reports error -> `PlaybackStatus.ERROR` -> error panel with retry / open in browser | `PlayerController.fail`, `VideoStage` |
| Where do thumbnails come from? | `img.youtube.com/vi/<id>/...` (loaded in background); generated poster as fallback | `ThumbnailLoader`, `ThumbnailView`, `PosterView` |
| How is the design based on the logo? | colours from the ribbon, perforations from the film strip, italic wide type from the wordmark | README section 4, `Theme` |
| How do you add a new movie/category? | one line in `movies.csv` | `MovieRepository` |
| OOP principles used? | encapsulation (immutable `Movie`), abstraction (`Navigator`, `MovieActionListener`), inheritance (custom controls extend `StackPane`/`Region`/`Pane`), composition (cards in tracks in rows), observer pattern (JavaFX properties) | everywhere |
| How did you test? | `CatalogRequirementsTest`; `--verify` for links; manual checklist below | `src/test` |

## Manual test checklist (run before the demo)
- [ ] Splash plays, intro sound heard, home appears
- [ ] 5 rows x 8 cards, exactly 5 visible, arrows / drag / trackpad reveal the rest
- [ ] Hover on any card: glow, play badge, sound
- [ ] Click a card: loading animation, trailer plays, sound
- [ ] Play/pause (button, click on video, Space), seek, volume, mute, -10s/+10s, full screen, Esc
- [ ] "Up next" switches trailer; Back returns to the same scroll position
- [ ] Search "ho" shows results; clearing restores home
- [ ] Unplug internet -> friendly error, no crash
- [ ] `--verify` shows all 40 trailers OK

## Demo order (5 minutes)
splash -> hero + nav -> scroll rows (hover, arrows) -> open trailer (loading animation) -> controls -> search -> `git log --graph` -> architecture slide.
