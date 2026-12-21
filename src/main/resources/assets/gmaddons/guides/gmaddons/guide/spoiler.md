---
navigation:
  title: Spoiler
  icon: minecraft:ender_eye
  position: 50
  parent: interactive.md
---

# Spoiler

A spoiler covers text until the reader clicks it.

## Example

The final boss is <Spoiler>a very large chicken</Spoiler>.

<Spoiler>
A whole section can be hidden too.

- Including lists
</Spoiler>

## Markdown

<Code>
```
The final boss is <Spoiler>a very large chicken</Spoiler>.
```
</Code>

## Attributes

Plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `cover` | Colour of the cover | dark grey |
| `hoverCover` | Colour of the cover under the mouse | lighter grey |
