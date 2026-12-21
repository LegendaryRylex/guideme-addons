---
navigation:
  title: Card and Grid
  icon: minecraft:item_frame
  position: 30
  parent: layout.md
---

# Card and Grid

A card is a bordered panel with an optional picture, icon and title. Give it an `href` and the whole card becomes a link that lights up on hover. A grid lays cards, or any blocks, out in equal columns.

## Example

<Grid columns="3" minWidth="110">
<Card title="Boxes" icon="minecraft:chest" href="box.md">
Padding, borders and backgrounds.
</Card>
<Card title="Tabs" icon="minecraft:bookshelf" href="tabs.md">
One section at a time.
</Card>
<Card title="Tables" icon="minecraft:crafting_table" href="table.md">
Cells that span rows and columns, with a longer description to show that every card in a row grows to the same height.
</Card>
</Grid>

<Card image="images/sample.png" title="A card with a picture">
The picture fills the card's width.
</Card>

## Markdown

<Code>
```
<Grid columns="3" minWidth="110">
<Card title="Boxes" icon="minecraft:chest" href="box.md">
Padding, borders and backgrounds.
</Card>
</Grid>
```
</Code>

## Attributes

On `Card`, plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `title` | Bold text at the top | none |
| `icon` | An item id shown before the title | none |
| `image` | A picture across the top of the card | none |
| `href` | A page, `page.md#heading`, or a web address | none |
| `innerPadding` | Padding around the title and text | `6` |

On `Grid`:

| Attribute | Value | Default |
|---|---|---|
| `columns` | Number of columns | `3` |
| `minWidth` | Narrowest a column may get. Fewer columns are used in a narrow window | none |
| `gap` | Space between cells | `6` |
| `rowGap` | Space between rows | same as `gap` |
| `equalHeight` | `{false}` lets each card keep its own height | `{true}` |
