# Phosphor icons

This module generates Compose vectors with Valkyrie from the subset of
[`@phosphor-icons/core` 2.1.1](https://www.npmjs.com/package/@phosphor-icons/core/v/2.1.1)
used by Nigaku. The [MIT license](src/main/assets/licenses/phosphor-icons.txt)
ships in the app's assets.

Use `Phosphor.Regular` by default. Use `Phosphor.AutoMirrored` for Regular
icons that follow layout direction, such as Back. Keep media transport
directions fixed. Use `Phosphor.Fill` for selected states and primary Play.

To add a glyph, copy its upstream SVG to the corresponding directory under
`src/main/valkyrieResources`. Use snake_case filenames without the weight
suffix. Preserve the 256-unit viewBox and paths, set width and height to 24,
and replace `currentColor` with black for Compose tinting. Match the copyright
header in adjacent files. Gradle generates the Kotlin properties.
