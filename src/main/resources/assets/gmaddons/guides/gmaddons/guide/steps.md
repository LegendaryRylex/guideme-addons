---
navigation:
  title: Steps
  icon: minecraft:ladder
  position: 10
  parent: widgets.md
---

# Steps

Steps number a sequence and join the numbers with a line, for setup guides and timelines.

## Example

<Steps>
<Step title="Gather wood">
Punch a few trees.
</Step>
<Step title="Make a crafting table">
Four planks in a square.
</Step>
<Step title="Build a pickaxe" marker="!">
The marker can be any short text.
</Step>
</Steps>

## Markdown

<Code>
```
<Steps>
<Step title="Gather wood">
Punch a few trees.
</Step>
<Step title="Make a crafting table">
Four planks in a square.
</Step>
</Steps>
```
</Code>

## Attributes

On `Steps`:

| Attribute | Value | Default |
|---|---|---|
| `accent` | Colour of the markers | the link colour |
| `markerText` | Colour of the numbers | white |
| `lineColor` | Colour of the joining line | the table border colour |
| `gap` | Space between steps | `8` |

On each `Step`:

| Attribute | Value | Default |
|---|---|---|
| `title` | Bold text beside the marker | none |
| `marker` | Text in the marker | the step's number |
