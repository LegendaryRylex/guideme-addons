---
navigation:
  title: Table
  icon: minecraft:crafting_table
  position: 40
  parent: layout.md
---

# Table

A table with cells that span several columns or rows, fixed column widths and vertical alignment, which Markdown tables cannot do.

## Example

<Table>
<TableRow header>
<TableCell>Tier</TableCell>
<TableCell colspan="2">Stats</TableCell>
</TableRow>
<TableRow>
<TableCell rowspan="2" valign="middle">Iron</TableCell>
<TableCell width="30%">Speed</TableCell>
<TableCell>6</TableCell>
</TableRow>
<TableRow>
<TableCell>Durability</TableCell>
<TableCell>250</TableCell>
</TableRow>
<TableRow background="#30FFAA00">
<TableCell>Gold</TableCell>
<TableCell>Speed</TableCell>
<TableCell align="right">12</TableCell>
</TableRow>
</Table>

## Attributes

On `Table`:

| Attribute | Value | Default |
|---|---|---|
| `border` | Width and colour of the grid lines, such as `1 #555555`, or `0 #000000` for none | `1` and the table border colour |
| `cellPadding` | Padding inside every cell | `3` |
| `fullWidth` | `{false}` lets the table shrink to its content | `{true}` |

On `TableRow`:

| Attribute | Value | Default |
|---|---|---|
| `header` | Bold text and a highlighted background | off |
| `background` | Background of every cell in the row | none |

On `TableCell`, plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `colspan` | Columns the cell covers | `1` |
| `rowspan` | Rows the cell covers | `1` |
| `width` | Width of the cell's column, in pixels or a percentage | fitted to the content |
| `valign` | `top`, `middle` or `bottom` | `top` |
