# Burgundy Rose Bouquet — Procedural Digital Floral Art in Java
**Created by Raksha** · Java 17+, no libraries
Run from this folder: `./run.sh png` → out/bouquet.png, `./run.sh video` → out/bouquet.mp4 (1080x1920, 30 fps, 15 s).
MP4 needs FFmpeg on PATH (`brew install ffmpeg`, `sudo apt install ffmpeg`, `winget install ffmpeg`).
Windows: `javac -encoding utf8 -d build src/*.java && java -cp build Main video`

## Files
Geometry: surfaces (roses, leaves, stems, black-and-gold wrap, ribbon, butterfly). Renderer: lighting, z-buffer, glyphs, bloom. Main: layout, camera, timeline, code panel, export.

## Math
- Petal: surface (u,v) wrapped around the flower axis; radius and height are functions of v and layer q, with a curled rim. Azimuth advances by the golden angle (2.39996 rad).
- Roses sit on a sunflower spiral (r = sqrt(i/N)). Stems and ribbon are cubic Beziers.
- Normals: cross product of finite differences. Light: ambient + Lambert + Blinn-Phong, with a light-space depth map for shadows.
- Screen: one depth-tested sample per 5x7 cell; material picks the glyph set, luminance picks the glyph. Depth differences darken creases.

## Config (bouquet.properties)
seed, roses (default 13, max 63), roseSize, spread (arrangement), petals, colors (6 hex, dark to light), butterflyX/Y (resting point).

## Author
Raksha — [github.com/sreeraksha0123](https://github.com/sreeraksha0123)

## Layout
src/ (Java), bouquet.properties, run.sh, REPORT.md, out/ (generated, git-ignored)

## Author
Created by Raksha (Sree Raksha S P), [@itzrakshie](https://itzrakshie.github.io/)
