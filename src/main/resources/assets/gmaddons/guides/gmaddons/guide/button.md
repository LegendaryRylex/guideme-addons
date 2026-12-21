---
navigation:
  title: Button and Badge
  icon: minecraft:stone_button
  position: 40
  parent: text.md
---

# Button and Badge

A button is a link that looks like a button. A badge is a small coloured label inside a line of text.

## Example

<Button href="card.md" icon="minecraft:item_frame">See cards</Button>

Buttons also sit inside text: <Button href="tabs.md">Tabs</Button> and <Button href="https://guideme.appliedenergistics.org" background="#FF6A3FA0">GuideMe website</Button>.

Badges label things: Tabs <Badge>NEW</Badge>, Table <Badge color="#FF2F5F8F">1.21.1</Badge>, Spoiler <Badge color="#FF8F2F2F">Optional</Badge>.

## Markdown

<Code>
```
<Button href="card.md" icon="minecraft:item_frame">See cards</Button>
Tabs <Badge>NEW</Badge>, Table <Badge color="#FF2F5F8F">1.21.1</Badge>
```
</Code>

## Attributes

On `Button`, plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `href` | A page, `page.md#heading`, or a web address | required |
| `icon` | An item id shown before the label | none |
| `textColor` | Colour of the label | white |

On `Badge`, plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `color` | Background colour | green |
| `textColor` | Colour of the text | white |
| `fontSize` | Size of the text | `0.8` |
