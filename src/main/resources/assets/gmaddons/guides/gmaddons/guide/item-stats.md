---
navigation:
  title: Item stats
  icon: minecraft:spyglass
  position: 30
  parent: widgets.md
---

# Item stats

`ItemStats` shows an item's numbers, read from the game itself, so they stay right when a mod or a pack changes them. Each row only shows when it applies to the item.

## Example

<Grid columns="3" minWidth="120" equalHeight={false}>
<ItemStats item="minecraft:diamond_pickaxe" />
<ItemStats item="minecraft:obsidian" />
<ItemStats item="minecraft:cooked_beef" />
</Grid>

<ItemStats item="minecraft:coal_block" title="Fuel block" />

## Markdown

<Code>
```
<ItemStats item="minecraft:obsidian" />
```
</Code>

## Rows

| Row | Shows for |
|---|---|
| Stack size | every item |
| Durability | tools, weapons and armour |
| Hunger restored, Saturation | food |
| Fuel | items that burn in a furnace, with how many items they smelt |
| Hardness, Blast resistance | blocks |
| Tool | blocks that mine faster with a tool, and the tier when the block needs one to drop |
| Light level | blocks that give off light |

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `item` | The item id | required |
| `title` | Text in the header. `title=""` hides the header | the item's name |
| `fullWidth` | Stretch the table across the page | off |
