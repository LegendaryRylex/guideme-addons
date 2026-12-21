---
navigation:
  title: Contents
  icon: minecraft:writable_book
  position: 10
  parent: site.md
---

# Contents

A contents list links to the headings on its page. Click an entry to jump to that heading.

<Contents title="On this page" />

## Example

The list at the top of this page comes from a single tag. It picks up every heading below the page title, down to the depth you set, and indents the deeper ones.

### A smaller heading

Level 3 headings sit indented under the level 2 heading before them.

## Markdown

<Code>
```
<Contents title="On this page" />
```
</Code>

## Attributes

| Attribute | Value | Default |
|---|---|---|
| `title` | A bold line above the list | none |
| `depth` | The deepest heading level listed, from 2 to 6 | `3` |

## Linking to a heading yourself

Any link can jump to a heading on any page: add `#` and the heading text in lowercase, with spaces turned into dashes, such as `contents.md#a-smaller-heading`.
