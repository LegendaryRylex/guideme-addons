---
navigation:
  title: Locked
  icon: minecraft:barrier
  position: 60
  parent: interactive.md
---

# Locked

`Locked` hides part of a page until the player has an advancement, so a guide can save late-game details until the player gets there. Until then it shows what unlocks it.

## Example

<Locked advancement="minecraft:end/kill_dragon">
You have freed the End, so this text shows.
</Locked>

<Locked advancement="minecraft:nether/all_effects" hint="Keep exploring to find out more.">
This text has its own hint.
</Locked>

The next tag is hidden completely while it is locked, so nothing shows below this line until the advancement is done.

<Locked advancement="minecraft:adventure/adventuring_time" hidden>
You have visited every biome.
</Locked>

## Markdown

<Code>
```
<Locked advancement="minecraft:end/kill_dragon">
You have freed the End, so this text shows.
</Locked>
```
</Code>

## Attributes

Plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `advancement` | The advancement id | required |
| `hint` | Text shown in place of the advancement's name | the advancement's name |
| `hidden` | Show nothing at all while locked | off |

Hover the locked box to see the advancement's description. An advancement the player has not seen yet, or a hidden one, shows as "an advancement you haven't found yet" so its name stays a secret. Text inside `Locked` is never found by the guide's search.

Use an advancement that has a display, an icon and a title. The server never sends you an advancement without one, so `Locked` can't see it done and stays locked.
