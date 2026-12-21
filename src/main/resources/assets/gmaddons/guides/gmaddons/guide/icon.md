---
navigation:
  title: Icon
  icon: minecraft:glow_item_frame
  position: 60
  parent: layout.md
---

# Icon

An icon puts a small picture inside a line of text: a sprite from the game's GUI, an image file, or an item.

## Example

Health <Icon sprite="minecraft:hud/heart/full" /> and hunger <Icon sprite="minecraft:hud/food_full" /> come from the game's own sprites.

Items work too: <Icon item="minecraft:diamond" size="12" /> diamonds.

## Markdown

<Code>
```
Health <Icon sprite="minecraft:hud/heart/full" />
<Icon item="minecraft:diamond" size="12" />
```
</Code>

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `sprite` | A GUI sprite id, such as `minecraft:hud/heart/full` | none |
| `src` | An image file beside the page | none |
| `item` | An item id | none |
| `size` | Width and height | `9` |
| `width`, `height` | One side, for a sprite or image that is not square | `size` |

Give exactly one of `sprite`, `src` or `item`.
