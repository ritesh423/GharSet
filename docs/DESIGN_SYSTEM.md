# Visual direction

## Design objective

LocalFix should feel like a calm, reliable operations tool made for real
property teams. It should not resemble a generic generated dashboard or a
consumer marketplace.

Working direction name: **Workshop Calm**.

## Principles

1. **Operational clarity over decoration** - current owner, urgency, status,
   and next action should be immediately visible.
2. **Native Android behavior** - use Material 3 interaction patterns and
   platform conventions instead of imitating a web dashboard.
3. **Restrained surfaces** - avoid unnecessary gradients, glass effects,
   oversized pills, excessive shadows, and decorative charts.
4. **Meaningful color** - reserve strong colors for actions, role cues, and
   status. Do not make every card colorful.
5. **Real states are part of the design** - loading, empty, error, offline,
   queued, retrying, and synchronized states must look intentional.
6. **Evidence is first-class** - issue and completion photos should be easy to
   inspect without overwhelming ticket details.
7. **Accessible by default** - target readable contrast, touch targets, text
   scaling, screen-reader labels, and alternatives to color-only meaning.

## Draft palette

The palette is deliberately expressed as replaceable design tokens. Exact
contrast and dark-theme values will be tested during Stage 1.

| Token | Draft value | Purpose |
|---|---:|---|
| Ink | `#17324D` | primary brand and high-trust actions |
| Service teal | `#167C80` | progress, synchronization, and supporting accents |
| Warm canvas | `#F5F6F2` | main light background |
| Paper | `#FFFFFF` | raised working surfaces |
| Graphite | `#25333D` | primary text |
| Muted slate | `#60717D` | secondary text and metadata |
| Amber | `#B56A00` | attention and approaching target time |
| Brick | `#B53A3A` | destructive actions and overdue states |

Color names will become semantic Compose tokens rather than being scattered
as hexadecimal values through UI code.

## Shape and spacing

- use an 8 dp spacing rhythm with 4 dp for compact internal adjustments;
- use moderate corners, generally 12-16 dp, rather than making every element
  a pill;
- use elevation sparingly and prefer borders or tonal separation;
- keep lists information-dense but comfortably tappable;
- prefer one obvious primary action on each screen.

## Typography

Begin with Android's native Material typography and a carefully tuned scale.
Do not add a fashionable display font merely to manufacture personality. The
ticket number, status, title, location, owner, and timing metadata need a clear
and repeatable hierarchy.

## Theme flexibility

Screens must depend on theme tokens, never one-off colors or text styles. This
lets us change the palette later without rewriting feature UI.
