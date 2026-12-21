---
navigation:
  title: Accordion
  icon: minecraft:chiseled_bookshelf
  position: 20
  parent: interactive.md
---

# Accordion

An accordion is a group of `Details` sections where only one is open at a time. Opening one closes the others.

## Example

<Accordion>
<Details summary="What is an accordion?" open>
A group of sections that share one open slot.
</Details>
<Details summary="Can it hold anything?">
Yes: lists, images, boxes and other tags.
</Details>
<Details summary="Can every section be closed?">
Click the open summary again to close it.
</Details>
</Accordion>

## Markdown

<Code>
```
<Accordion>
<Details summary="What is an accordion?" open>
A group of sections that share one open slot.
</Details>
<Details summary="Can it hold anything?">
Yes: lists, images, boxes and other tags.
</Details>
</Accordion>
```
</Code>

## Attributes

`Accordion` takes none. Each `Details` inside it takes `summary`, and `open` on one of them opens it when the page loads.
