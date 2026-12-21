---
navigation:
  title: Details
  icon: minecraft:barrel
  position: 10
  parent: interactive.md
---

# Details

A details section hides its content behind a summary line. Click the summary to open or close it.

## Example

<Details summary="How do I open this?">
You just did. Click the summary line again to close it.

Anything can go inside: lists, images, boxes and other tags.
</Details>

<Details summary="This one starts open" open>
Add `open` to show the content when the page loads.
</Details>

## Markdown

<Code>
```
<Details summary="How do I open this?">
You just did. Click the summary line again to close it.
</Details>

<Details summary="This one starts open" open>
Add `open` to show the content when the page loads.
</Details>
```
</Code>

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `summary` | The line you click | required |
| `open` | Yes or no | no |

Pages are rebuilt each time you open them, so every section goes back to its starting state when you leave the page.
