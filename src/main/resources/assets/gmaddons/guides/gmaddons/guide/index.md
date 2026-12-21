---
navigation:
  title: Home
  icon: minecraft:book
  position: 0
---

# GuideMe Addons

GuideMe Addons adds layout and styling tags that any GuideMe guide can use, the same way it uses `Row` or `Color`. Each page in this guide covers one tag: what it renders, the Markdown that makes it, and every attribute it takes.

<Grid columns="3" minWidth="110">
<Card title="Layout" icon="minecraft:scaffolding" href="layout.md">
Boxes, rows, cards, tables and pictures.
</Card>
<Card title="Text" icon="minecraft:writable_book" href="text.md">
Styled text, tooltips, callouts and code.
</Card>
<Card title="Interactive" icon="minecraft:lever" href="interactive.md">
Sections the reader opens, tabs and slideshows.
</Card>
<Card title="Widgets" icon="minecraft:comparator" href="widgets.md">
Steps, progress bars and item stats.
</Card>
<Card title="Site" icon="minecraft:map" href="site.md">
Contents, page links, themes and the menu.
</Card>
</Grid>

## Where the tags work

The tags work in every guide once the mod is installed, including guides a pack defines with `guide.json`. A guide that uses them needs GuideMe Addons as a dependency. Without it, GuideMe shows a red error block in place of each tag.

## Colours

Any attribute that takes a colour accepts a hex value, `#RRGGBB` or `#AARRGGBB` with alpha first, or a symbolic colour id such as `gold` or `light_purple`. A guide's own `custom_colors` from its `guide.json` work as well.

## Yes or no attributes

Attributes such as `bold` or `open` switch something on when you write the name alone. Write `bold={false}` to switch it off again inside a styled area.
