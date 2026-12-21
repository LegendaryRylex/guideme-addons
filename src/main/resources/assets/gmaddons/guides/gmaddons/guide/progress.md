---
navigation:
  title: Progress
  icon: minecraft:experience_bottle
  position: 20
  parent: widgets.md
---

# Progress

A progress bar shows a value against a maximum, for tiers, stats or how far through a chapter the reader is.

## Example

<Progress value="70" label="70%" />

<Progress value="3" max="5" color="#FFE0A030" height="6" />

<Progress value="250" max="1561" label="Iron: 250 uses" color="#FFB0B0B0" textColor="#FF202020" height="12" />

## Markdown

<Code>
```
<Progress value="70" label="70%" />
<Progress value="3" max="5" color="#FFE0A030" height="6" />
```
</Code>

## Attributes

Plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `value` | How much is filled | `0` |
| `max` | The full amount | `100` |
| `label` | Text in the middle of the bar | none |
| `color` | Colour of the filled part | green |
| `trackColor` | Colour of the empty part | faint white |
| `textColor` | Colour of the label | white |
| `height` | Height of the bar | `10` |
