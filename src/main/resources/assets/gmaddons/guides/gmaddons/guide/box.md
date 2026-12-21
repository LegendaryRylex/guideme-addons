---
navigation:
  title: Box
  icon: minecraft:chest
  position: 10
  parent: layout.md
---

# Box

A box groups blocks and gives them padding, a border and a background, like a `div` styled with CSS. It can hold anything a page can: paragraphs, lists, images and other tags.

## Example

<Box padding="6" border="1 #FF7A7A7A" background="#40000000">
**Tip:** this box has 6 pixels of padding, a grey border and a dark background.
</Box>

<Box padding="4 8" margin="6 0" borderLeft="2 gold" align="center">
Centred text with a gold bar down the left side.
</Box>

<Box padding="4" border="1 aqua" fullWidth={false}>
A box that shrinks to fit its content.
</Box>

## Backgrounds and hover

<Box padding="6" gradient="#FF3A4A6A #FF1A2030" border="1 #FF4A5A7A">
A vertical gradient from one colour to another.
</Box>

<Box padding="6" gradient="to right #FF6A2A9A #FFC0308A #FFE07A3A">
A gradient across the box, through three colours.
</Box>

<Box padding="10" backgroundImage="images/tile.png" backgroundRepeat="repeat" border="2 #FF6A4AD8">
A small picture repeated to fill the box, like a website's tiled background.
</Box>

<Box width="60%" margin="6 auto" padding="6" border="1 gold" align="center">
A margin of `6 auto` centres a box that is narrower than the page.
</Box>

<Box padding="6" backgroundSprite="minecraft:widget/button" align="center">
A GUI sprite from the game, stretched with its own nine-slice borders.
</Box>

<Box padding="6" panel>
GuideMe's own panel look.
</Box>

<Box padding="6" border="1 #FF7A7A7A" hoverBackground="#30FFFFFF" hoverBorder="gold">
Hover this box: its background and border change.
</Box>

## Markdown

<Code>
```
<Box padding="6" border="1 #FF7A7A7A" background="#40000000">
**Tip:** this box has 6 pixels of padding, a grey border and a dark background.
</Box>

<Box padding="4 8" margin="6 0" borderLeft="2 gold" align="center">
Centred text with a gold bar down the left side.
</Box>

<Box padding="4" border="1 aqua" fullWidth={false}>
A box that shrinks to fit its content.
</Box>
```
</Code>

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `padding` | 1 to 4 numbers in CSS order: top, right, bottom, left | `0` |
| `margin` | 1 to 4 numbers in CSS order. `auto` on both sides centres a box with a `width` or `maxWidth`, and on the left alone pushes it to the right | `0` |
| `border` | A width and a colour, such as `1 #555555` | none |
| `borderTop`, `borderRight`, `borderBottom`, `borderLeft` | A width and a colour for one side | none |
| `background` | A colour | none |
| `gradient` | Two or more colours from top to bottom, such as `#303030 #101010`. Start with `to right`, `to left` or `to top` to turn it | none |
| `backgroundImage` | An image beside the page. It stretches to fill the box unless `backgroundRepeat` or `backgroundSize` says otherwise | none |
| `backgroundRepeat` | `repeat`, `repeat-x`, `repeat-y` or `no-repeat`. A repeated image keeps its own size | `no-repeat` |
| `backgroundSize` | `stretch`, `cover`, `contain`, `auto` for the image's own size, or a width and an optional height in pixels or percentages | `stretch` |
| `backgroundPosition` | Where the image sits: `left`, `center`, `right`, `top`, `bottom`, or two percentages | `top left` |
| `backgroundSprite` | A GUI sprite id, such as `minecraft:widget/button`, drawn with its nine-slice borders | none |
| `panel` | GuideMe's panel look | off |
| `hoverBackground` | A colour laid over the box while the mouse is on it | none |
| `hoverBorder` | The border colour while the mouse is on it | none |
| `align` | `left`, `center` or `right` for the text inside | `left` |
| `gap` | Space between the blocks inside | `0` |
| `fullWidth` | `{false}` shrinks the box to its content | `{true}` |

The colour sits at the back, then the sprite, then the image, with the gradient on top. A see-through gradient over an image tints it.

The row, column and width attributes are on [Rows and columns](flex.md).
