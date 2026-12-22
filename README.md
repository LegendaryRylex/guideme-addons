# GuideMe Addons

GuideMe Addons adds layout and styling tags to GuideMe, the in-game guide book mod. Any guide can use them once the mod is installed, including guides a modpack defines with `guide.json`. It also adds a page checker and a search across every guide in the pack.

## Tags

- **Box.** Puts padding, margins, borders and a background around a group of blocks. It also lays blocks out in rows, with widths, centring, gradients, tiled images, GUI sprites and hover colours.
- **Span.** Sets the colour, size, font and decoration of a run of text inside a paragraph.
- **Image.** Shows an image at the width or height you choose, floated left or right, with an optional caption. A strip of frames plays as an animation.
- **Tooltip.** Shows plain or Markdown text when a phrase or a group of blocks is hovered.
- **Contents.** Lists the headings on the page as links.
- **Details and Accordion.** Sections that open and close when their summary line is clicked. In an Accordion, opening one closes the others.
- **Tabs.** Shows one section at a time behind a row of titles.
- **Table.** Cells that span columns and rows, with a set total width, column width limits and vertical alignment. A table can float beside text and images.
- **Card and Grid.** Linked cards with a picture, icon and title, laid out in equal columns.
- **Callout, Button, Badge, Icon and Spoiler.** Notes and warnings, button links, small labels, inline pictures and hidden text.
- **Audio.** A button that plays any sound from a `sounds.json`, and stops it on a second click.
- **Steps, Progress, Carousel and Code.** Numbered steps, progress bars, slides and code blocks with a copy button.
- **Breadcrumbs and PageNav.** Links back up the guide, and to the previous and next page.
- **Locked.** Hides part of a page until the player has one or more advancements, or a KubeJS or FTB Teams stage, and shows it as a box, a spoiler cover or scrambled text. A locked section opens as soon as it is earned. A `locked` key in a page's frontmatter keeps a whole page out of the menu and search until then.
- **ItemStats.** A table of an item's stack size, durability, food, fuel, hardness, blast resistance, tool and light level, read from the game.
- **Themes.** A `theme.json` of named styles sets a page's background, text colour, reading width, the look of its recipe boxes and default tag attributes.
- **Navigation menu.** The same `theme.json` can restyle the guide's sidebar, or turn it into a website-style header with drop-down menus.

Colours take a hex value or any of GuideMe's colour ids, and a guide's own custom colours work too. A tag with a bad attribute shows GuideMe's red error block with the line it came from.

## Tools

- **Page checker.** `/gmaddons check` finds the errors on every page of every guide in the pack without opening them, including broken links and frontmatter GuideMe shows no error for, and each result opens its page on click.
- **Search every guide.** An "All guides" link on the guide search screen searches every guide in the pack at once.
- **Guide search in JEI.** Start a JEI search with `?` to list matching guide pages from every guide, and click one to open it.
- **Live preview.** One client setting reloads every guide's pages, theme and images from disk as you save them, with no Java arguments. Guides in `kubejs/assets` or an unzipped resource pack are found on their own.
- **Reopen Last Guide Page.** A key, unbound by default, that opens the guide page you last had open, scrolled to where you left it.

## Using these tags in your guide

A guide that uses these tags needs GuideMe Addons installed. Without it, GuideMe shows a red error block in place of each tag and the text inside it.

- **Modpacks.** Include GuideMe Addons in the pack.
- **Mods.** List `gmaddons` as a required dependency in your `neoforge.mods.toml`, or bundle it in your jar with NeoForge's Jar-in-Jar.

## Examples

The mod ships its own guide, GuideMe Addons Examples, with a page for each tag: what it renders, the Markdown that makes it and every attribute it takes. Get it with `/guideme give @s gmaddons:guide`.
