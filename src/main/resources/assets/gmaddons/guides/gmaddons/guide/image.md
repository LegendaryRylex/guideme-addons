---
navigation:
  title: Image
  icon: minecraft:painting
  position: 50
  parent: layout.md
---

# Image

An image with a size you choose. Give a width or a height alone and the other follows the picture's shape. Images wider than the page shrink to fit.

## Example

<Image src="images/sample.png" width="160" title="A 160 pixel wide image" />

<Image src="images/sample.png" height="32" float="left" />
This image is 32 pixels tall and floats to the left, so the text wraps beside it.<br clear="all" />

Floating works the same way as GuideMe's own `FloatingImage`, with a size added. When the text beside a floating image is shorter than the image, end it with GuideMe's `<br clear="all" />` so the next block starts below the image.

<Image src="images/sample.png" width="160" caption="A caption sits under the image." />

An animated image is a vertical strip of frames, like a Minecraft `.png.mcmeta` animation:

<Image src="images/strip.png" frames="4" frametime="10" width="32" />

## Markdown

<Code>
```
<Image src="images/sample.png" width="160" title="A 160 pixel wide image" />

<Image src="images/sample.png" height="32" float="left" />
This image is 32 pixels tall and floats to the left,
so the text wraps beside it.<br clear="all" />
```
</Code>

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `src` | The image path, relative to the page | required |
| `width` | Width in pixels | the image's own size |
| `height` | Height in pixels | the image's own size |
| `float` | `left`, `right` or `none` | `none` |
| `title` | Text shown when you hover the image | none |
| `caption` | Text under the image, wrapped to its width | none |
| `captionColor` | Colour of the caption | grey |
| `frames` | Number of frames stacked top to bottom in the image | `1` |
| `frametime` | Game ticks each frame shows for, 20 to a second | `1` |

Without a width or height, an image shows at a quarter of its pixel size, the same as a Markdown image.
