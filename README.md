# VividPlay

> A calm, focused media player for local video and audio files, built with JavaFX.

[![Java](https://img.shields.io/badge/Java-21-1f2937?logo=openjdk&logoColor=white)](https://adoptium.net/temurin/releases/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.2-8de1c0?logo=java&logoColor=10221c)](https://openjfx.io/)
[![License](https://img.shields.io/badge/license-MIT-9bc2ff.svg)](LICENSE)

## Live demo

Open the [VividPlay live browser demo](https://htmlpreview.github.io/?https://raw.githubusercontent.com/MahmoudAlmodalal/vividplay-javafx/main/docs/index.html). It runs entirely in the browser: choose a local video or audio file, or drag one into the player. The file is previewed locally and is not uploaded.

The desktop application is the primary product. The browser page is a lightweight companion demo because JavaFX applications do not run directly as a static GitHub Pages application.

## What changed

VividPlay is the professionalized successor to the original `vedioPlayer` repository. The project now uses a descriptive repository name, a standard root-level Maven layout, a dedicated Java package, a consistent dark visual system, and a working browser preview.

| Area | Improvements |
| --- | --- |
| Product identity | Renamed to **VividPlay** with consistent application, artifact, and package names. |
| Desktop UX | Added file picker, drag-and-drop loading, play/pause, stop, seeking, volume, mute, fullscreen, keyboard shortcuts, status feedback, and graceful error handling. |
| Build setup | Upgraded to Java 21 and stable JavaFX 21.0.2, with explicit `javafx-media` support. |
| Web demo | Added a dependency-free browser preview under `docs/` and verified it through a public HTML preview link. |
| Repository quality | Flattened the project structure, removed placeholder class names, and replaced the starter README with release-ready documentation. |

## Run the desktop app

### Requirements

You need **JDK 21** and a shell environment. Maven is included through the Maven Wrapper, so a separate Maven installation is not required.

### macOS, Linux, or Git Bash

```bash
git clone https://github.com/MahmoudAlmodalal/vividplay-javafx.git
cd vividplay-javafx
./mvnw clean javafx:run
```

### Windows PowerShell

```powershell
git clone https://github.com/MahmoudAlmodalal/vividplay-javafx.git
cd vividplay-javafx
.\mvnw.cmd clean javafx:run
```

VividPlay supports the media formats available through the JavaFX media backend on the host operating system. H.264/AAC in an MP4 container is generally the safest cross-platform choice.

## Controls

| Action | How to use it |
| --- | --- |
| Open media | Use **Open media**, **Choose a file**, or `Ctrl/Cmd + O`. |
| Play or pause | Use the **Play** button or press the spacebar. |
| Seek | Drag the timeline slider. |
| Volume | Adjust the volume slider or use **Mute**. |
| Fullscreen | Use **Fullscreen** or press `F11`. |
| Drag and drop | Drop a supported local media file anywhere in the desktop window. |

## Project structure

```text
.
├── docs/index.html                              # Browser demo for GitHub Pages
├── src/main/java/module-info.java              # Java module definition
├── src/main/java/com/mahmoud/vividplay/
│   ├── VividPlayApplication.java                # JavaFX entry point
│   └── VividPlayController.java                  # Playback and UI logic
├── src/main/resources/com/mahmoud/vividplay/
│   ├── vividplay-view.fxml                      # Interface layout
│   └── styles.css                                # Visual system
├── pom.xml
└── README.md
```

## Development notes

The browser demo intentionally uses only native HTML, CSS, and JavaScript so it can be served from GitHub Pages without a build pipeline. It is not a replacement for the JavaFX desktop application; it gives visitors an immediately usable preview of the player experience.

Before opening a pull request, run the build and test lifecycle:

```bash
./mvnw clean verify
```

## License

This project is released under the MIT License. See [LICENSE](LICENSE).
