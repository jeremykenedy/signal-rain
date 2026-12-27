# Configuration

Open Signal Rain from the TV launcher and use the remote to set preferences. Choices persist locally and are applied at the next screensaver start.

| Setting | Choices | Default |
| --- | --- | --- |
| Stream density | Sparse, balanced, dense, packed, random | Balanced |
| Fall speed | Slow, normal, fast, random | Normal |
| Stream colors | Green, cool blue, warm amber, random | Green |
| Glow strength | Dim, standard, bright, random | Standard |
| Glyph style | Bars, fragments, circuits, random | Fragments |
| Randomize all settings each start | Off, on | Off |

Per-setting random choices are selected once when each dream starts. Randomize all selects the original color and motion options at the same time. The additional rendering controls keep your selections.

Glow strength changes the luminous marks. It does not alter the television's display brightness.

## Rendering controls

| Key | Choices | Default |
| --- | --- | --- |
| `scene_depth` | `shallow`, `layered`, `deep` | `layered` |
| `camera` | `still`, `drift`, `travel` | `drift` |
| `bloom` | `off`, `soft`, `bright` | `soft` |
| `trail` | `short`, `balanced`, `long` | `balanced` |
| `render_quality` | `efficient` (720 pixels wide), `balanced` (960), `high` (1440), `ultra` (1920) | `balanced` |
| `frame_rate` | `24`, `30`, `60` | `30` |

The rendering surface keeps the display aspect ratio. The width is a maximum and never exceeds the window width. Android scales it to the display. Frame rate is a cap, and slower GPUs may draw fewer frames. Use Efficient and 24 fps on slower TVs. These controls are available through the same settings provider as the original options. Existing preferences remain in place during an upgrade.

Scene depth changes the number of independent stream planes. Camera motion changes parallax and travel. Density adjusts the fraction of active columns on each plane, so it no longer names a fixed number of streams. Bloom controls light around glyphs, while trail changes the duration of each fading column. Glyph choices select bars, alphanumeric fragments or circuit symbols.

## Host application settings contract

The settings provider authority is `com.jeremykenedy.signalrain.settings`:

- `content://com.jeremykenedy.signalrain.settings/schema` returns setting keys, titles, types, defaults, choices, and random support.
- `content://com.jeremykenedy.signalrain.settings/settings` returns current key/value pairs.

Update one supported choice through `ContentResolver.update()` on the `settings` URI with `ContentValues` named `key` and `value`. Unsupported keys and values throw `IllegalArgumentException`. Boolean values are the strings `true` or `false`. Query the schema rather than assuming new options exist.

The provider exposes visual preferences only. It does not expose device or account data and it does not make network requests.
