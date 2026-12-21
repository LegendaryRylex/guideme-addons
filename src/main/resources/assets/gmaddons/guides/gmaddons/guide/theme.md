---
navigation:
  title: Themes
  icon: minecraft:painting
  position: 30
  parent: site.md
---

<Style name="night" />

# Themes

A theme file gives a whole page one look. This page uses the `night` style from this guide's `theme.json`: a dark background, light text, a centred reading column, a border on every box, and a darker menu with gold highlights.

<Box>
This box has no attributes of its own. Its border and padding come from the theme.
</Box>

<Box border="1 gold">
Attributes written on a tag still win over the theme.
</Box>

## The theme file

Put `theme.json` beside the guide's `index.md`. It lists named styles. Each style can set the page look and default attributes for any GuideMe Addons tag.

A page picks a style with `<Style name="...">` at its top. A page with no `Style` tag gets the first style in the file. With no file at all, pages look as they always have.

A guide without its own `theme.json` uses `assets/gmaddons/theme.json` from any resource pack or KubeJS. A resource pack can also replace a guide's own `theme.json` by putting one at the same path.

## Page settings

| Setting | Value |
|---|---|
| `background` | A colour behind the whole page |
| `gradient` | Two or more colours, as on a [Box](box.md) |
| `backgroundImage` | An image behind the whole page |
| `backgroundRepeat`, `backgroundSize`, `backgroundPosition` | How the image fills the page, as on a [Box](box.md) |
| `color` | The text colour of the whole page |
| `maxWidth` | Width of the reading column, in pixels or a percentage. The column is centred |
| `padding` | 1 to 4 numbers around the page content |

The page background stays still while the page scrolls, except a repeated image, which scrolls with the text.

## Tag defaults

A style's `tags` object holds default attributes for each tag, by tag name. A default applies wherever the tag leaves that attribute out.

<Code title="theme.json">
```json
{
  "styles": [
    {
      "name": "night",
      "page": { "background": "#FF16181D", "color": "#FFD8DCE6", "maxWidth": "420" },
      "tags": { "Box": { "border": "1 #FF4A5266", "padding": "6" } }
    }
  ]
}
```
</Code>

## The menu

The same file can restyle the guide's navigation menu, or turn it into a header bar with drop-down menus, and each style can give the menu its own colours. See [Navigation menu](menu.md).
