# Java Fractal Viewers

## About

Java Mandelbrot viewers: a small Eclipse RCP plugin, and David Leberknight's Fractal applet with some refactoring.

## Context

This repository has two Eclipse projects:

- [`fractal.plugin`](fractal.plugin): a small Eclipse RCP application. It draws the Mandelbrot set.
- [`net.gui.fractal`](net.gui.fractal): the Fractal applet and application by David Leberknight (version 2.9, 5 March 2001). The code is in the package `net.gui.fractal` and has some refactoring.

## Mandelbrot plugin (`fractal.plugin`)

![The plugin window with the Mandelbrot set](doc/fractal-plugin.png)

The plugin is an Eclipse RCP application for Java 6. It has one view. The view calculates the Mandelbrot set in a background Eclipse `Job`. The calculation uses a maximum of 255 iterations and a palette of 256 colors. When the job is done, the view shows the image. A change of the window size starts a new calculation. Each mouse click zooms in.

### Run the plugin on macOS

These steps use macOS on Apple silicon, the [Eclipse 4.33 platform](https://download.eclipse.org/eclipse/downloads/drops4/R-4.33-202409030240/index.html) and JDK 17. For a different system, download the applicable Eclipse platform file from the same page, and change the commands.

Before you start:

- Install JDK 17, for example [Amazon Corretto 17](https://docs.aws.amazon.com/corretto/latest/corretto-17-ug/downloads-list.html).
- Clone this repository.

Do all the steps in the same terminal window.

1. Make an empty folder and go to it:

   ```sh
   mkdir fractal-plugin-run
   cd fractal-plugin-run
   ```

2. Download the Eclipse 4.33 platform and extract it:

   ```sh
   curl -L -O https://download.eclipse.org/eclipse/downloads/drops4/R-4.33-202409030240/eclipse-platform-4.33-macosx-cocoa-aarch64.tar.gz
   tar -xzf eclipse-platform-4.33-macosx-cocoa-aarch64.tar.gz
   ```

3. Set these variables. Change `REPO` to the path of your clone:

   ```sh
   REPO=~/java-fractal-viewers
   ECLIPSE="$PWD/Eclipse.app/Contents/Eclipse"
   ECLIPSE_JARS=$(find "$ECLIPSE/plugins" -name '*.jar' | tr '\n' ':')
   ```

4. Compile the plugin:

   ```sh
   mkdir -p build/classes
   javac --release 8 -cp "$ECLIPSE_JARS" -d build/classes $(find "$REPO/fractal.plugin/src" -name '*.java')
   ```

   JDK 17 cannot make class files for Java 6. The option `--release 8` makes class files for Java 8.

5. Make the plugin jar and copy it to the `dropins` folder of Eclipse:

   ```sh
   cp -R "$REPO/fractal.plugin/plugin.xml" "$REPO/fractal.plugin/META-INF" "$REPO/fractal.plugin/icons" build/classes/
   (cd build/classes && jar cfm ../fractal.plugin_1.0.0.jar META-INF/MANIFEST.MF .)
   mkdir -p "$ECLIPSE/dropins"
   cp build/fractal.plugin_1.0.0.jar "$ECLIPSE/dropins/"
   ```

6. Make the settings file `custom.ini`:

   ```sh
   printf '%s\n' 'org.eclipse.ui/defaultPerspectiveId=fractal.plugin.perspective' 'org.eclipse.ui/showIntro=false' > custom.ini
   ```

   Without these settings, Eclipse shows its Resource perspective and its Welcome page, and the plugin view does not show.

7. Start the plugin:

   ```sh
   JDK_HOME=$(/usr/libexec/java_home -v 17)
   Eclipse.app/Contents/MacOS/eclipse -vm "$JDK_HOME/lib/libjli.dylib" -application fractal.plugin.application -pluginCustomization "$PWD/custom.ini" -data "$PWD/workspace"
   ```

   The `-vm` option must point to the JDK. If it points to `/usr/bin/java`, Eclipse does not start.

8. If the window does not come to the front, click **Eclipse** in the Dock.

Known limitations:

- The center of the image is always (−1.5, 0). A click zooms in on this point, not on the point that you click.
- Each click writes the zoom values to the console.

## Fractal applet (`net.gui.fractal`)

![The Fractal Explorer window with the Mandelbrot set in the rainbow color map](doc/fractal-explorer.png)

David Leberknight wrote Fractal as an example for a course on object-oriented programming and design at the University of Colorado. The header of [`Fractal.java`](net.gui.fractal/src/net/gui/fractal/Fractal.java) describes the design.

The program draws the Mandelbrot set and Julia sets. In the window, you can do these tasks:

- Drag a rectangle with the mouse to zoom in.
- Set the number of iterations, the color map and the corners of the image.
- Draw a Julia set: select **Draw Julia Set**, then click a point in a Mandelbrot image.
- Go to the previous image or the next image, or delete an image.

The refactoring changes these items:

- `ComplexPoint` uses `m_` and `p_` names and `Double` values.
- `ControlPanel.getIterations` gives the iteration count as an `Integer`. `Fractal` uses this value. The `IntWrapper` class is removed.

### Run the applet as an application

Before you start, install a JDK. These steps use JDK 17, for example [Amazon Corretto 17](https://docs.aws.amazon.com/corretto/latest/corretto-17-ug/downloads-list.html).

1. Go to the root folder of your clone of this repository.

2. Compile the source files:

   ```sh
   javac -d out $(find net.gui.fractal/src -name '*.java')
   ```

   The compiler shows warnings about the deprecated Applet API. These warnings are not errors.

3. Start the application:

   ```sh
   java -cp out net.gui.fractal.Fractal -w 800 -h 800 -c 1024
   ```

   The options `-w` and `-h` set the width and the height of the image. The option `-c` sets the number of colors.

Known limitations:

- The refactoring removed the check of the iteration count. If the value is not a number, the program does not draw, and the console shows "Fractal ERROR". The program accepts a value less than 1.
- The applet HTML example in the header of `Fractal.java` uses the old class name `fractal.Fractal`.

### Credit

The code in `net.gui.fractal` is by David Leberknight, © 2000. His notice says: "Anyone may use this code for any reason at any time, provided that they give an appropriate reference to this source, and send David some email". The original applet page was `http://www.softwarefederation.com/fractal.html`.
