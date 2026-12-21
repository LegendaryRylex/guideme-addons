---
navigation:
  title: Navigation menu
  icon: minecraft:compass
  position: 40
  parent: site.md
---

# Navigation menu

A guide's `theme.json` can replace GuideMe's sidebar with a menu of its own: a sidebar in your own width and colours, or a header bar across the top with drop-down menus, like a website. This guide uses the header.

A guide whose theme file has no `navigation` settings keeps GuideMe's own sidebar.

## Header

Set `"layout": "header"`. Every top-level page, one with no `parent`, becomes an item in the header. Hover an item to open a drop-down of the pages under it, and click it to open its own page. The page you are on is underlined in the header and marked in its drop-down.

When the window is too narrow for every item, the ones that do not fit go into a **More** drop-down at the end, so the header stays one row.

Pages more than one level down show in one of two ways, set with `submenus`:

- `indent` lists them inside the same drop-down, indented under their parent.
- `flyout` lists only the next level. Hovering a page that has pages of its own opens a second menu beside it.

## Sidebar

Set `"layout": "sidebar"`, or leave `layout` out. The sidebar keeps GuideMe's tree with your width and colours. When the window is too narrow for it, it folds into a thin strip on the left that opens when the mouse is over it.

## Settings

These go in the `navigation` object at the top of `theme.json` and apply to the whole guide.

| Setting | Value | Default |
|---|---|---|
| `layout` | `sidebar` or `header` | `sidebar` |
| `width` | Width of the sidebar in pixels, 60 to 400 | `150` |
| `submenus` | `indent` or `flyout`, for pages more than one level down in the header | `indent` |
| `align` | Where the header items sit: `left`, `center` or `right` | `left` |

## Look

These go in the same `navigation` object, and a style can change them for its own pages.

| Setting | Value | Default |
|---|---|---|
| `background` | A colour behind the header or sidebar | dark |
| `gradient`, `backgroundImage`, `backgroundRepeat`, `backgroundSize`, `backgroundPosition`, `backgroundSprite` | The same as on a [Box](box.md#backgrounds-and-hover) | none |
| `color` | Text colour | GuideMe's text colour |
| `hoverColor` | Text colour under the mouse | GuideMe's link colour |
| `hoverBackground` | Background under the mouse | dark grey |
| `currentColor` | Text colour of the page you are on | `color` |
| `currentBackground` | Background of the page you are on | faint blue |
| `menuBackground` | Background of a drop-down | near black |
| `menuBorder` | Border of a drop-down | faint white |
| `separator` | The line under the header | faint white |
| `font` | A font id, such as `minecraft:uniform` | the game's font |
| `bold` | `true` or `false` | `false` |
| `fontSize` | Text size, `0.5` to `3` times normal | `1` |

Colours here are hex values or GuideMe's own colour names, such as `link` or `body_text`.

## A look per style

A style in the theme file can carry its own `navigation` object with look settings. Pages that use the style show the menu in those colours. Open [Themes](theme.md) to see it: its `night` style turns the header dark with gold highlights.

A style cannot change `layout`, `width`, `submenus` or `align`, so the menu keeps its shape from page to page.

<Code title="theme.json">
```json
{
  "navigation": {
    "layout": "header",
    "submenus": "flyout",
    "gradient": "#E0262A38 #E0121418",
    "hoverColor": "#FFFFD27A"
  },
  "styles": [
    {
      "name": "night",
      "navigation": { "background": "#FF0C0D10", "currentBackground": "#40E8B04A" }
    }
  ]
}
```
</Code>
