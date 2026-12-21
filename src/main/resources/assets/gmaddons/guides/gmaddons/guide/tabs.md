---
navigation:
  title: Tabs
  icon: minecraft:bookshelf
  position: 30
  parent: interactive.md
---

# Tabs

Tabs show one section at a time, with a row of titles to switch between them.

## Example

<Tabs>
<Tab title="Overview">
The first tab opens when the page loads.
</Tab>
<Tab title="Crafting">
Each tab holds any blocks: **text**, lists, images and other tags.

- One
- Two
</Tab>
<Tab title="Tips">
<Box padding="4" background="#40000000">A box inside a tab.</Box>
</Tab>
</Tabs>

## Attributes

On `Tabs`:

| Attribute | Value | Default |
|---|---|---|
| `selected` | The tab that opens first, counting from 1 | `1` |
| `accent` | Colour of the line under the open tab | the link colour |
| `activeBackground` | Background of the open tab's title | the navigation highlight |
| `hoverBackground` | Background of a hovered title | the navigation hover colour |
| `borderColor` | Colour of the line under the titles | the table border colour |

On each `Tab`:

| Attribute | Value | Default |
|---|---|---|
| `title` | The text on its title | required |
