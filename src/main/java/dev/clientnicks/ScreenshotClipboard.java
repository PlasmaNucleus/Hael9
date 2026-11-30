package dev.clientnicks;

import com.mojang.blaze3d.platform.NativeImage;
import dev.clientnicks.VisualSettings;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;

public final class ScreenshotClipboard {
    private ScreenshotClipboard() {
    }

    public static void copy(NativeImage nativeImage) {
        if (!VisualSettings.get("autoCopyScreenshot")) {
            return;
        }
        try {
            int n = nativeImage.getWidth();
            int n2 = nativeImage.getHeight();
            if (n <= 0 || n2 <= 0 || (long)n * (long)n2 > 120000000L) {
                return;
            }
            int[] nArray = (int[])nativeImage.getPixelsABGR().clone();
            Thread thread = new Thread(() -> {
                try {
                    BufferedImage bufferedImage = new BufferedImage(n, n2, 2);
                    int[] nArray2 = new int[nArray.length];
                    for (int i = 0; i < nArray.length; ++i) {
                        int n3 = nArray[i];
                        int n4 = n3 >>> 24;
                        int n5 = n3 >>> 16 & 0xFF;
                        int n6 = n3 >>> 8 & 0xFF;
                        int n7 = n3 & 0xFF;
                        nArray2[i] = n4 << 24 | n7 << 16 | n6 << 8 | n5;
                    }
                    bufferedImage.setRGB(0, 0, n, n2, nArray2, 0, n);
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageData(bufferedImage), null);
                }
                catch (Throwable throwable) {
                    System.err.println("[hael9] Screenshot clipboard unavailable: " + String.valueOf(throwable));
                }
            }, "hael9-screenshot-clipboard");
            thread.setDaemon(true);
            thread.start();
        }
        catch (Throwable throwable) {
            System.err.println("[hael9] Screenshot pixels could not be read: " + String.valueOf(throwable));
        }
    }

    private record ImageData(Image image) implements Transferable
    {
        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{DataFlavor.imageFlavor};
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor dataFlavor) {
            return DataFlavor.imageFlavor.equals(dataFlavor);
        }

        @Override
        public Object getTransferData(DataFlavor dataFlavor) throws UnsupportedFlavorException {
            if (!this.isDataFlavorSupported(dataFlavor)) {
                throw new UnsupportedFlavorException(dataFlavor);
            }
            return this.image;
        }
    }
}

