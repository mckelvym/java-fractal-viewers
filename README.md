# Java Fractal Viewers

## About

Java Mandelbrot viewers: a small Eclipse RCP plugin, and David Leberknight's Fractal applet with a few refactorings.

## Context

This repository has two Eclipse projects:

- [`net.gui.fractal`](net.gui.fractal): the Fractal applet and application by David Leberknight (version 2.9, 5 March 2001), in the package `net.gui.fractal`, with a few refactorings.
- [`fractal.plugin`](fractal.plugin): a small Eclipse RCP application that draws the Mandelbrot set.

## Fractal applet (`net.gui.fractal`)

David Leberknight wrote Fractal as an example for a course on object-oriented programming and design at the University of Colorado. The header of [`Fractal.java`](net.gui.fractal/src/net/gui/fractal/Fractal.java) describes its design.

![The Fractal Explorer window with the Mandelbrot set in the rainbow color map](doc/fractal-explorer.png)

The program draws the Mandelbrot set and Julia sets. In the window, you can:

- drag a rectangle with the mouse to zoom in
- set the number of iterations, the color map and the corners of the image
- select **Draw Julia Set** and then click a point in a Mandelbrot image to draw the Julia set of that point
- go to the previous or next image, or delete an image

The refactorings change these items:

- `ComplexPoint` uses `m_` and `p_` names and `Double` values.
- `ControlPanel.getIterations` returns the iteration count as an `Integer`, and `Fractal` uses this value in place of the `IntWrapper` class. `IntWrapper` is removed.

To build and run the application (the code compiles with JDK 17, with warnings about the deprecated Applet API):

```sh
javac -d out $(find net.gui.fractal/src -name '*.java')
java -cp out net.gui.fractal.Fractal -w 800 -h 800 -c 1024
```

The `-w` and `-h` options set the image size, and `-c` sets the number of colors.

Known limitations:

- The refactoring removed the check of the iteration count. If the value is not a number, the drawing stops and the console shows "Fractal ERROR". A value less than 1 is not rejected.
- The applet HTML example in the header of `Fractal.java` still uses the old class name `fractal.Fractal`.

## Mandelbrot plugin (`fractal.plugin`)

![The plugin window with the Mandelbrot set](doc/fractal-plugin.png)

The plugin is an Eclipse RCP application for Java 6 with one view. The view calculates the Mandelbrot set in a background Eclipse `Job`, with a maximum of 255 iterations and a palette of 256 colors, and draws the result when the job is done. A resize starts a new calculation, and each mouse click zooms in.

To run it, open the project in Eclipse with the Plug-in Development Environment and launch it as an Eclipse application.

It also runs without the IDE, on the Eclipse 4.33 platform with Java 17:

1. Compile the sources against the jars in the `plugins` folder of Eclipse.
2. Put the classes, `plugin.xml`, `META-INF` and `icons` in a jar with the manifest of the project, and copy the jar to the `dropins` folder of Eclipse.
3. Make a file `custom.ini` with these two lines:

   ```
   org.eclipse.ui/defaultPerspectiveId=fractal.plugin.perspective
   org.eclipse.ui/showIntro=false
   ```

4. Start Eclipse:

   ```sh
   eclipse -vm JDK_HOME/lib/libjli.dylib -application fractal.plugin.application \
       -pluginCustomization custom.ini -data WORKSPACE
   ```

Without `custom.ini`, Eclipse shows its own perspective and Welcome page in place of the plugin view. On macOS, `-vm` must point to a JDK, not to `/usr/bin/java`.

The 2010 version of `View.java` drew the image outside the paint event, and all jobs used the same buffer. On macOS with Eclipse 4.33, its view stayed empty, and a job that finished late could cause a `NullPointerException`. The current version keeps a separate buffer for each job and draws the last image in the paint listener.

Known limitations:

- The center of the image is always (−1.5, 0). A click zooms in on this point, not on the point that you click.
- Each click writes the zoom values to the console.

## Credits

The code in `net.gui.fractal` is by David Leberknight, © 2000. His notice says: "Anyone may use this code for any reason at any time, provided that they give an appropriate reference to this source, and send David some email". The original applet page was `http://www.softwarefederation.com/fractal.html`.
