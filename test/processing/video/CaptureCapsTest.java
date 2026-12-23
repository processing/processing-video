package processing.video;

import java.util.Arrays;
import org.freedesktop.gstreamer.Caps;
import org.freedesktop.gstreamer.Gst;

/** Standalone regression test, using real GStreamer caps without a camera. */
public final class CaptureCapsTest {
  private static void check(String name, String input, String... expected) {
    String[] actual = Capture.parseCaps(Caps.fromString(input));
    if (!Arrays.equals(actual, expected)) {
      throw new AssertionError(name + ": expected " + Arrays.toString(expected)
          + ", got " + Arrays.toString(actual));
    }
  }

  public static void main(String[] args) {
    Gst.init();
    try {
      check("reported camera",
          "video/x-raw, format=YUY2, width=1280, height=720, framerate=10/1, pixel-aspect-ratio=1/1",
          "size=1280x720,fps=10");
      check("permuted fields with width last",
          "video/x-raw, framerate=10/1, height=720, format=YUY2, width=1280",
          "size=1280x720,fps=10");
      check("legacy range and multiple heights",
          "video/x-raw, width=640, height=(int){480,600}, format=YUY2, framerate=(fraction)[5/1,30000/1001]",
          "size=640x480,fps=29", "size=640x600,fps=29");
      check("skip missing and unsupported dimensions, then keep the next mode",
          "video/x-raw, height=480, framerate=30/1; "
          + "video/x-raw, width=(int)[16,1920], height=480, framerate=30/1; "
          + "video/x-raw, width=320, height=240, framerate=15/1",
          "size=320x240,fps=15");
      check("exclude encoded and GPU-only modes",
          "image/jpeg,width=640,height=480,framerate=30/1; "
          + "video/x-raw(memory:GLMemory),width=640,height=480,framerate=30/1");
      check("empty caps", "EMPTY");
      System.out.println("6 capture capability cases passed");
    } finally {
      Gst.deinit();
    }
  }
}
