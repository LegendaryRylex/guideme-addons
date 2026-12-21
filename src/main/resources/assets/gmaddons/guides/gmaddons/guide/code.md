---
navigation:
  title: Code
  icon: minecraft:command_block
  position: 50
  parent: text.md
---

# Code

Wrap a fenced code block in `Code` to give it a dark panel, a title and a button that copies the code to the clipboard. Long lines wrap at the edge of the page.

## Example

<Code title="kubejs/server_scripts/recipes.js">
```js
ServerEvents.recipes(event => {
  event.shaped('minecraft:diamond', ['AAA', 'AAA', 'AAA'], { A: 'minecraft:dirt' })
})
```
</Code>

## Markdown

<Code>
```
<Code title="recipes.js">
(a fenced code block)
</Code>
```
</Code>

## Attributes

Plus every `Box` attribute:

| Attribute | Value | Default |
|---|---|---|
| `title` | Text in the header | the fence's language, such as `js` |
| `background` | Panel colour | dark grey |
| `textColor` | Colour of the code | light grey |
