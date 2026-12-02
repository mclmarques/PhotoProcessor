# Photo Processor

Modern desktop application for high-performance batch image processing, powered by JavaFX 21, AtlantaFX, and the native Thunder Engine C++ core via JNA (Java Native Access).

---

## Prerequisites & System Requirements

### Hardware Requirements (runtime)
On startup, the application verifies the system hardware:
- **CPU:** Minimum 8 logical CPU cores/threads.
- **RAM:** Minimum 12 GB free memory on a system with at least 16 GB total system memory.
  *(A confirmation dialog will appear if hardware thresholds are not met).*

### Software & Environment
- **Operating System:** Linux x86_64
- **Java Development Kit:** JDK 21
- **Display Server:** X11 or Wayland (required for JavaFX GUI)
- **Gradle:** Wrapper included (`./gradlew`)

---

## Native Engine Dependency (`libThunder.so`)

Photo Processor connects to the native **Thunder Engine** via JNA.
The shared library must be placed in:
```
src/main/resources/linux-x86-64/libThunder.so
```

Alternatively, specify the library path at runtime:
```bash
./gradlew run -Djna.library.path=/path/to/Thunder-master/build
```

---

## Compiling Photo Processor

To build the project and assemble classes using the Gradle wrapper:

```bash
./gradlew build
```

---

## Running the Application

### 1. Launching GUI
Ensure your terminal has access to a graphical display (`$DISPLAY` set), then run:
```bash
./gradlew run
```

### 2. Using Lua Image Processing Scripts
Photo Processor applies image processing chains defined in Lua scripts. A sample script is provided in `sample_script.lua`:

```lua
-- Example MVP Lua script for Thunder engine
function process()
    -- Apply Gaussian Blur (kernel sizes must be odd integers: 3, 5, 7, 9, 15, ...)
    GAUSSIAN_BLUR({ksizeX=15, ksizeY=15})
    
    -- Adjust brightness and contrast
    CONVERT_SCALE_ABS({alpha=1.2, beta=10})
end
```

Supported image processing operations:
- `GAUSSIAN_BLUR({ksizeX=..., ksizeY=...})`
- `CONVERT_SCALE_ABS({alpha=..., beta=...})`
- `CVT_COLOR({code=...})`
- `RESIZE({dsizeX=..., dsizeY=...})`
- `THRESHOLD({thresh=..., maxval=..., type=...})`
- `FLIP({flipCode=...})`

### 3. Workflow in the UI
1. Click **Load Image** to choose images for processing.
2. Click **Output Folder** to specify where output images are written.
3. Click **Add Script** to load your `.lua` script (e.g. `sample_script.lua`).
4. Click **Start** to trigger the batch processing engine.

---

## Creating Standalone Distributions

To bundle Photo Processor into standalone `.tar` and `.zip` distribution packages:

```bash
./gradlew assembleDist
```

Artifacts will be output to `build/distributions/`.

---
