---
navigation:
  title: Tooltip
  icon: minecraft:spyglass
  position: 20
  parent: text.md
---

# Tooltip

A tooltip shows extra text when you hover a phrase. The phrase is underlined so readers know there is more to see.

## Example

Hover <Tooltip text="Tooltips can hold a whole sentence of explanation.">this phrase</Tooltip> to see its tooltip.

The tooltip on <Tooltip text="No underline here." underline={false}>this one</Tooltip> has no underline.

A <Tooltip>rich tooltip<TooltipContent>**Rich tooltips** take *Markdown*, with <Span color="gold">colours</Span> and more.</TooltipContent></Tooltip> puts its content in a `TooltipContent` tag.

<Tooltip>
<TooltipContent>
Any blocks can have a tooltip.

- Lists
- Images
- Boxes
</TooltipContent>
<Box padding="6" border="1 #FF7A7A7A">Hover anywhere on this box.</Box>
</Tooltip>

## Markdown

<Code>
```
Hover <Tooltip text="Tooltips can hold a whole sentence of explanation.">this phrase</Tooltip> to see its tooltip.

The tooltip on <Tooltip text="No underline here." underline={false}>this one</Tooltip> has no underline.
```
</Code>

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `text` | The tooltip text | required unless the tooltip has a `TooltipContent` tag |
| `underline` | Yes or no, for a tooltip on a phrase | yes |

A tooltip around blocks also takes every `Box` attribute.
