---
navigation:
  title: Carousel
  icon: minecraft:painting
  position: 40
  parent: interactive.md
---

# Carousel

A carousel shows one slide at a time, with arrows and dots to move between them. It can also move on by itself.

## Example

<Carousel interval="5">
<Slide>
<Image src="images/sample.png" width="200" />

The first slide.
</Slide>
<Slide>
<Callout type="tip">Slides hold any blocks.</Callout>
</Slide>
<Slide>
The third slide. With `interval` set, the carousel moves on every few seconds, and stops while the mouse is over it.
</Slide>
</Carousel>

## Markdown

<Code>
```
<Carousel interval="5">
<Slide>
The first slide.
</Slide>
<Slide>
The second slide.
</Slide>
</Carousel>
```
</Code>

## Attributes

On `Carousel`, plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `interval` | Seconds before it moves to the next slide by itself | off |
| `accent` | Colour of the current slide's dot | the link colour |

`Slide` takes none.
