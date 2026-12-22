# Rooted design system

Mood: calm, warm, editorial. A well-made book, not a SaaS dashboard.
"Fall. Rise. Keep growing."

## Never
- Inter, Roboto-only or system-default typography as the identity.
- Purple or blue, neon, gradients, glassmorphism, glows.
- Cards inside cards, every section in its own card, heavy shadows.
- Centred giant page titles. Stacks of full-width pill buttons as navigation.
- Emojis as icons. Mixed icon families.
- Bouncy, playful or constant animation. Confetti. Gamified badges.
- Shame language, red warning screens.

## Colour (light)
background #F5F1E7 (warm ivory)
surface #FBF9F4   surfaceRaised #FFFFFF (sparingly)
surfaceVariant #E8E5DC
primary #172E29 (forest)   onPrimary #F5F1E7
secondary #29453A (deep green)   onSecondary #F5F1E7
tertiary #6D9879 (sage, positive accents)
accent #D7B982 (gold, fills/indicators ONLY, never body text)
accentText #7A5F2E (darker gold, for small gold labels on ivory)
textPrimary #1A2420   textSecondary #5B6660   outline #D6D1C4

## Colour (dark, hand-tuned, not inverted)
background #0F1513   surface #151D1A   surfaceRaised #1C2622
surfaceVariant #1E2824
primary #A9C9B1 (light sage)   onPrimary #0F1513
secondary #6D9879   tertiary #8FB39A
accent #D7B982   accentText #D7B982
textPrimary #ECE7DA   textSecondary #A7ADA4   outline #2C3833

## Typography
Fonts bundled in res/font (static TTFs, not variable, not downloadable):
- Literata: Regular, Italic, Medium, SemiBold
- Figtree: Regular, Medium, SemiBold
Roles (all in sp so system font scaling works):
- display (big counters): Literata SemiBold 56/60
- headline (page titles): Literata Medium 30/38, left-aligned
- title (section titles): Literata Medium 20/28
- label (section eyebrows): Figtree SemiBold 12/16, UPPERCASE, letterSpacing 1.2sp, accentText colour
- body: Figtree Regular 16/24
- bodySmall: Figtree Regular 14/20, textSecondary
- button: Figtree SemiBold 15/20
- scripture: Literata Regular 18/30, verse numbers Figtree 11sp accentText, superscript-style
- scriptureReference: Figtree Medium 13/18 textSecondary
- prayer: Literata Regular 18/30, generous paragraph spacing
Screens must never hardcode fontSize. Use the typography tokens only.

## Spacing
4, 8, 12, 16, 20, 24, 32, 48, 64 dp in a RootedSpacing object (8pt base grid).
Screen horizontal padding 20dp. Sections separated by 24-32dp.
Minimum touch target 48dp.

## Shape
Default corner radius 4dp. Segmented controls 10dp. Buttons 12dp. Cards 16dp.
Bottom sheets 24dp top corners.
Grouped cards (16dp corners, flat surfaceRaised, hairline dividers inside) are
allowed ONLY for lists and controls (e.g., Settings, Preferences).
Reading content (scripture, prayers, journal text) stays directly on the background.
No cards inside cards, no heavy shadows.

## Icons
Material Symbols Rounded only, imported as vector drawables, with outlined
and filled variants for navigation. 24dp, weight 400.

## Motion
Motion guides attention; it never decorates.
Durations: short 150ms, medium 250ms, long 400ms.
Easing: standard CubicBezier(0.2, 0, 0, 1); emphasizedDecelerate CubicBezier(0.05, 0.7, 0.1, 1).
- Tab change: fade + 12dp vertical slide, medium.
- First Home open per session: sections fade and rise 16dp, staggered 50ms, max 6 items.
- Press: scale to 0.97 with a no-bounce spring.
- Number change: digits roll vertically (AnimatedContent), medium.
- Respect reduced motion: if the system animator duration scale is 0, skip all of these.
All values live in RootedMotion.kt.

## Voice
Gentle, direct, adult. "Begin again." "Welcome back." "Every step matters."