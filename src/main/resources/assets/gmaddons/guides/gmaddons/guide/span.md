---
navigation:
  title: Span
  icon: minecraft:name_tag
  position: 10
  parent: text.md
---

# Span

A span styles a run of text inside a paragraph: its colour, size, font and decoration.

## Example

This is <Span color="#55FFFF" fontSize="1.5">large aqua text</Span> in a normal sentence.

You can <Span underline>underline</Span>, <Span strikethrough>strike through</Span>, <Span bold italic>make bold and italic</Span> or <Span shadow color="gold">add a shadow</Span> to any phrase.

Fonts change too: <Span font="minecraft:default">the regular game font</Span> or <Span font="minecraft:alt">the enchanting table font</Span>.

## Markdown

<Code>
```
This is <Span color="#55FFFF" fontSize="1.5">large aqua text</Span> in a normal sentence.

You can <Span underline>underline</Span>,
<Span strikethrough>strike through</Span>,
<Span bold italic>make bold and italic</Span>
or <Span shadow color="gold">add a shadow</Span>.

Fonts change too: <Span font="minecraft:default">the regular game font</Span>
or <Span font="minecraft:alt">the enchanting table font</Span>.
```
</Code>

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `color` | A colour | inherited |
| `fontSize` | A scale, where `1` is normal size | `1` |
| `bold`, `italic`, `underline`, `strikethrough`, `shadow` | Yes or no | inherited |
| `font` | A font id, such as `minecraft:default` or `minecraft:alt` | `minecraft:uniform` |
