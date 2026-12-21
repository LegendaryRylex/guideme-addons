---
navigation:
  title: Audio
  icon: minecraft:jukebox
  position: 70
  parent: interactive.md
---

# Audio

`Audio` is a button that plays a sound. Click it again to stop the sound, and leaving the page stops it too.

## Example

<Audio sound="minecraft:music_disc.cat">Play "cat"</Audio>

Buttons also sit inside text, like this villager <Audio sound="minecraft:entity.villager.ambient" /> or this low harp note <Audio sound="minecraft:block.note_block.harp" pitch="0.5" />.

## Your own sounds

`sound` takes any sound named in a `sounds.json`, from the game, a mod or a resource pack. To play your own `.ogg`, put it in a resource pack or `kubejs/assets` beside a `sounds.json` that names it, then use that name.

## Markdown

<Code>
```
<Audio sound="minecraft:music_disc.cat">Play "cat"</Audio>
<Audio sound="minecraft:block.note_block.harp" pitch="0.5" />
```
</Code>

## Attributes

Plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `sound` | A sound id from any `sounds.json` | required |
| `volume` | Loudness, from `0` | `1` |
| `pitch` | Playback speed and pitch, above `0` | `1` |
| `textColor` | Colour of the label and the play icon | white |
