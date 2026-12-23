# Procedural Digital Floral Art in Java
Author: Raksha (Sree Raksha S P), @itzrakshie

## Objective
A 1080×1920, 15 s artwork of burgundy roses, black-and-gold wrapping, a satin bow and a gold butterfly, generated from code with no image assets.

## Design
- **Geometry:** every object is a parametric surface sampled into a point cloud. Roses vary in petal count, size, openness, spin, ripple and tone, from a fixed seed.
- **Wrapping:** angular folded sheets (base point to a two-edge peak) with gilt borders set by edge distance.
- **Butterfly:** Bezier wing outlines patterned with veins, arcs and a lattice; wings rotate about the body axis.

## Rendering pipeline
1. Bake ambient, Lambert, Blinn-Phong and shadow-map lighting once per static point.
2. Apply bloom scale, camera yaw, perspective and zoom.
3. Depth-test into 4×6 px character cells; darken creases from depth differences.
4. Pick glyphs by material and luminance, add gold glints and bloom.
5. Pipe frames to FFmpeg.

## Timeline
0–3 s butterfly enters; 2–7 s bouquet forms and blooms; 7–12.5 s close-up; 12.6 s onward closing credit.

## Limitations
Stylised rather than photographic. Geometry is surface-only (no true petal thickness). Built and run on JDK 21; Java 17 and Windows are untested.
