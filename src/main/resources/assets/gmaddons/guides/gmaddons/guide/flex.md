---
navigation:
  title: Rows and columns
  icon: minecraft:scaffolding
  position: 20
  parent: layout.md
---

# Rows and columns

A `Box` with `direction="row"` lays its children side by side, like a CSS flex row. Child boxes can take a fixed `width`, or `grow` to share the space that is left. A row wraps onto a new line when it runs out of room.

## Fixed and growing children

<Box direction="row" gap="4">
<Box width="80" padding="4" background="#40FF5555">80 pixels</Box>
<Box grow="1" padding="4" background="#4055FF55">Grows to fill the rest</Box>
<Box width="25%" padding="4" background="#405555FF">25%</Box>
</Box>

## Spreading children out

<Box direction="row" justify="space-between" padding="4" border="1 #FF7A7A7A">
<Box padding="4" background="#40FFFF55">Left</Box>
<Box padding="4" background="#40FFFF55">Middle</Box>
<Box padding="4" background="#40FFFF55">Right</Box>
</Box>

<Box direction="row" justify="center" alignItems="center" gap="6" padding="4" border="1 #FF7A7A7A">
<Box padding="8 4" background="#4055FFFF">Tall</Box>
<Box padding="2 4" background="#4055FFFF">Short, centred</Box>
</Box>

## Wrapping

<Box direction="row" gap="4">
<Box width="30%" padding="4" background="#40AA55FF">One</Box>
<Box width="30%" padding="4" background="#40AA55FF">Two</Box>
<Box width="30%" padding="4" background="#40AA55FF">Three</Box>
<Box width="30%" padding="4" background="#40AA55FF">Four wraps</Box>
</Box>

## Attributes

On the row:

| Attribute | Value | Default |
|---|---|---|
| `direction` | `row` or `column` | `column` |
| `justify` | `start`, `center`, `end`, `space-between` or `space-around` | `start` |
| `alignItems` | `start`, `center` or `end` | `start` |
| `wrap` | `{false}` keeps every child on one line | `{true}` |
| `gap` | Space between children | `0` |
| `rowGap` | Space between wrapped lines | same as `gap` |

On a child box:

| Attribute | Value | Default |
|---|---|---|
| `width` | Pixels, such as `80`, or a percentage, such as `25%` | its content |
| `maxWidth` | Pixels or a percentage | none |
| `grow` | A share of the space left over, such as `1` | `0` |
