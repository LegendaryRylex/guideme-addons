---
navigation:
  title: Locked
  icon: minecraft:barrier
  position: 60
  parent: interactive.md
---

# Locked

`Locked` hides part of a page until you have an advancement or a stage, so a guide can save late-game details for later. Until then it shows what unlocks it.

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

## Stages

With KubeJS or FTB Teams installed, `stage` gates on a game stage instead. `mode` picks what shows while it is locked: the box above, a `spoiler` cover the size of the content, the content with its text `obfuscate`d and its pictures blanked, or nothing at all with `hidden`. Without either mod, a `stage` section stays locked.

<Locked stage="gmaddons_example" mode="spoiler" hint="Unlocks with the gmaddons_example stage">
This text sits under a cover until you have the stage.
</Locked>

<Locked stage="gmaddons_example" mode="obfuscate" hint="Unlocks with the gmaddons_example stage">
This text is scrambled until you have the stage, and so is this item: <ItemImage id="minecraft:diamond" />
</Locked>

## Locking a whole page

A `locked` key in a page's frontmatter locks the whole page. Until it unlocks, the page and the pages under it in the menu are left out of the menu and out of search, and a link to it shows the locked box in place of the page.

<Button href="locked-page.md">Open the locked page</Button>

<Code>
```
---
navigation:
  title: Locked page
  parent: interactive.md
locked:
  advancement: minecraft:story/enter_the_end
  hint: Reach the End to read this page.
---
```
</Code>

`locked` takes `advancement`, `stage` and `hint`, which work as they do on the tag. With both an advancement and a stage, the page needs both.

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
| `advancement` | The advancement id | one of `advancement` or `stage` |
| `stage` | A KubeJS player stage or FTB Teams team stage | one of `advancement` or `stage` |
| `mode` | `box`, `spoiler`, `obfuscate` or `hidden` | `box` |
| `hint` | Text shown in place of the whole "Unlocks with..." line | "Unlocks with the advancement" and its name, or "Keep progressing to unlock this" for a stage |
| `hidden` | Same as `mode="hidden"` | off |

Hover the locked box to see the advancement's description. An advancement you haven't seen yet, or a hidden one, shows as "an advancement you haven't found yet" so its name stays a secret. Text inside `Locked` is never found by the guide's search.

Use an advancement that has a display, an icon and a title. The server never sends you an advancement without one, so `Locked` can't see it done and stays locked.
