---
navigation:
  title: Callout
  icon: minecraft:bell
  position: 30
  parent: text.md
---

# Callout

A callout draws attention to a note, a tip, a warning or a danger, with a coloured bar, an icon and a title.

## Example

<Callout type="note">
Callouts hold any blocks, like a box.
</Callout>

<Callout type="tip">
Shift-click to move a whole stack.
</Callout>

<Callout type="warning" title="Mind the lava">
The title can be anything.
</Callout>

<Callout type="danger" icon="minecraft:creeper_head">
The icon can be any item.
</Callout>

<Callout type="tip" title="Click to open" collapsed>
A collapsed callout starts closed. Click its title to open it.
</Callout>

## Markdown

<Code>
```
<Callout type="warning" title="Mind the lava">
The title can be anything.
</Callout>
```
</Code>

## Attributes

Plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `type` | `note`, `tip`, `warning` or `danger` | `note` |
| `title` | The title. An empty `title=""` hides it | the type's name |
| `icon` | An item id, or `none` | one per type |
| `color` | Colour of the bar, title and tint | one per type |
| `collapsible` | Click the title to close and open the callout | off |
| `collapsed` | Starts closed. Implies `collapsible` | off |
