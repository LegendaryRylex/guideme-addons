---
navigation:
  title: Table
  icon: minecraft:crafting_table
  position: 40
  parent: layout.md
---

# Table

A table with cells that span several columns or rows, set widths and vertical alignment, which Markdown tables cannot do. It can also float beside text and images.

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

## Width and column limits

`width` on `Table` sets its total width, in pixels or a percentage of the page. `minWidth` and `maxWidth` on a cell set limits for that cell's whole column, which the table keeps to while it stretches or shrinks.

<Table width="70%">
<TableRow header>
<TableCell maxWidth="40">Ore</TableCell>
<TableCell minWidth="60">Found</TableCell>
</TableRow>
<TableRow>
<TableCell>Iron</TableCell>
<TableCell>Most layers, more in mountains</TableCell>
</TableRow>
</Table>

<Code>
```
<Table width="70%">
<TableRow header>
<TableCell maxWidth="40">Ore</TableCell>
<TableCell minWidth="60">Found</TableCell>
</TableRow>
...
</Table>
```
</Code>

## Beside other content

`float="left"` or `float="right"` puts the table to one side, and the text after it wraps around it, the same as a floating `Image`. A floating table shrinks to its content unless it has a `width`. End the text beside it with `<br clear="all" />` when it is shorter than the table.

<Table float="left" width="45%">
<TableRow header>
<TableCell>Tier</TableCell>
<TableCell>Speed</TableCell>
</TableRow>
<TableRow>
<TableCell>Iron</TableCell>
<TableCell>6</TableCell>
</TableRow>
<TableRow>
<TableCell>Gold</TableCell>
<TableCell>12</TableCell>
</TableRow>
</Table>

<Image src="images/sample.png" height="40" float="right" />

This table floats left and the image floats right, so this text runs between them. Gold tools mine fastest but wear out quickly.<br clear="all" />

<Code>
```
<Table float="left" width="45%">
...
</Table>

<Image src="images/sample.png" height="40" float="right" />

This table floats left and the image floats right,
so this text runs between them.<br clear="all" />
```
</Code>

To line a table up with other blocks in a row, put it in a `Box` with `direction="row"` and give it a `width`.

<Box direction="row" gap="6" alignItems="center">
<Table width="50%">
<TableRow>
<TableCell>Stack size</TableCell>
<TableCell>64</TableCell>
</TableRow>
<TableRow>
<TableCell>Fuel</TableCell>
<TableCell>No</TableCell>
</TableRow>
</Table>
<Image src="images/sample.png" height="32" />
</Box>

<Code>
```
<Box direction="row" gap="6" alignItems="center">
<Table width="50%">
...
</Table>
<Image src="images/sample.png" height="32" />
</Box>
```
</Code>

## Attributes

On `Table`:

| Attribute | Value | Default |
|---|---|---|
| `border` | Width and colour of the grid lines, such as `1 #555555`, or `0 #000000` for none | `1` and the table border colour |
| `cellPadding` | Padding inside every cell | `3` |
| `width` | Total width, in pixels or a percentage | the full page width |
| `fullWidth` | `{false}` lets the table shrink to its content | `{true}`, or `{false}` when floating |
| `float` | `left`, `right` or `none` | `none` |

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
| `minWidth` | Narrowest the cell's column can get | none |
| `maxWidth` | Widest the cell's column can get | none |
| `valign` | `top`, `middle` or `bottom` | `top` |
