---
navigation:
  title: Page navigation
  icon: minecraft:compass
  position: 20
  parent: site.md
---

<Breadcrumbs />

# Page navigation

`Breadcrumbs` shows where a page sits in the guide, as links back up the tree. It is at the top of this page. `PageNav` adds links to the previous and next page in the guide's order. It is at the bottom of this page.

Both follow the guide's navigation, so they update by themselves when pages are added or moved.

## Markdown

<Code>
```
<Breadcrumbs />
<PageNav />
```
</Code>

## Attributes

On `Breadcrumbs`:

| Attribute | Value | Default |
|---|---|---|
| `separator` | Text between the links | ` › ` |

`PageNav` takes every `Box` attribute.

<PageNav />
