# 🎨 GAL-X Design System & Ergonomics Guide

This guide documents the visual hierarchy stabilization rules, layout ergonomics, and dual pagination design system employed in **GAL-X**.

---

## 1. Design Tokens & Color Palette

GAL-X uses a curated dark cybernetic palette engineered for high contrast and visual appeal:

| Token Name | Color Code | Purpose |
| :--- | :--- | :--- |
| **VoidBlack** | `#0B0E14` | Primary app background |
| **DarkSurface** | `#141A24` | Container and card surface background |
| **DarkSurfaceVariant** | `#1E2736` | Selected state & thumbnail bounds background |
| **GlassBorder** | `#2A3B5C` | Subtle card borders & outlines |
| **NeonCyan** | `#00F2FE` | Primary accent, selected icons, and active CTA fill |
| **MagentaPink** | `#FF007F` | Secondary gradient accent & branding highlights |
| **EmeraldGreen** | `#00E676` | Completion checkmarks & positive status |

---

## 2. Layout Hierarchy Stabilization Strategy

### Problem Addressed
In typical multi-step or multi-tab camera/editing apps, switching tabs or wizard steps causes container heights to expand or collapse. This shifts primary action buttons vertically, forcing the user's thumb and eyes to hunt for buttons.

### The GAL-X Solution

```
+-----------------------------------------------------------------+
|                       HeaderBar (LOCKED)                        |
+-----------------------------------------------------------------+
|                    ModeSwitcherBar (LOCKED)                     |
+-----------------------------------------------------------------+
|             Central Stage Container (min = 440.dp)               |
|      (Content swaps inside fixed bounds with animations)        |
+-----------------------------------------------------------------+
|                     Anchored Action Dock                        |
|  1. Primary CTA Button (LOCKED AT PERMANENT Y-POSITION)          |
|  2. Bottom Utility Pills (PREVIEW AVATAR & CANVAS FRAME)        |
+-----------------------------------------------------------------+
```

- **Unclipped Stage Container**: `Box(modifier = Modifier.fillMaxWidth().heightIn(min = 440.dp).animateContentSize())` holds content without pushing bottom elements.
- **Anchored Dock**: The primary CTA button (`⚡ TRANSFORM SELFIE NOW`) and bottom utility pills remain locked at identical screen Y-coordinates across all views.

---

## 3. Dual Pagination Navigation

To make style filter browsing effortless on mobile devices, GAL-X provides dual navigation controls in the **Advanced Filter Array**:

1. **Header Pill Navigation (`[ ‹ Page 1 of 3 › ]`)**:
   - Integrated into the section header row.
   - Allows instant page switching directly from the top without scrolling.
2. **Bottom Pagination Control Bar (`[ ‹ Prev ]` + `● ○ ○` + `[ Next › ]`)**:
   - Outlined navigation buttons that automatically disable on boundary pages.
   - Glowing page indicator dots reflecting active position (`Page 1`, `Page 2`, `Page 3`).
