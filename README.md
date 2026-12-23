# Burgundy Rose Bouquet
### Procedural Digital Floral Art in Java

**Created by Sree Raksha S P** · Java 17+ · No external libraries

An experiment in transforming mathematics and code into digital floral art.

A procedurally generated bouquet featuring burgundy roses, detailed petals, leaves, stems, elegant black-and-gold wrapping, a satin ribbon, and a golden butterfly.

## Preview

The project generates:
- `out/bouquet.png` — High-resolution bouquet artwork.
- `out/bouquet.mp4` — Animated bouquet video (1080 × 1920, 30 FPS, 15 seconds).

## Run the Project

### Requirements
- Java JDK 17 or later
- FFmpeg (required only for MP4 generation)

### Windows (CMD)

Compile the Java source:

```cmd
javac -encoding utf8 -d build src\*.java
```

Generate the bouquet image:

```cmd
java -cp build Main png
```

Generate the animation:

```cmd
java -cp build Main video
```

### FFmpeg installation

Install FFmpeg if you want to generate the MP4:

```cmd
winget install ffmpeg
```

Restart CMD after installation and verify:

```cmd
ffmpeg -version
```

## Project Structure

```text
RoseBouquet/
├── src/
│   ├── Main.java
│   ├── Geometry.java
│   └── Renderer.java
├── bouquet.properties
├── run.sh
├── README.md
├── REPORT.md
└── out/
    ├── bouquet.png
    └── bouquet.mp4
```

## Technical Concepts

- **Procedural Geometry:** Mathematical surfaces used to generate petals, flowers, leaves and stems.
- **Golden Angle:** 2.39996 radians for organic petal placement.
- **Sunflower Spiral:** Rose arrangement using radial positioning.
- **Bezier Curves:** Used for stems and ribbon geometry.
- **Lighting:** Ambient, Lambertian and Blinn–Phong shading.
- **Depth Rendering:** Z-buffer-based visibility and shadows.
- **Character Rendering:** Material-dependent glyphs and luminance-based shading.

## Configuration

The `bouquet.properties` file controls:

- Random seed
- Number of roses (default 13, maximum 63)
- Rose size and arrangement spread
- Petal configuration
- Colour palette
- Butterfly position

## Author

**Sree Raksha S P**

GitHub: [@itzrakshie](https://github.com/itzrakshie)

Portfolio: [itzrakshie.github.io](https://itzrakshie.github.io/)

---

*Created with curiosity. Built with Java.*