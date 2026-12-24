package dev.clientnicks;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import org.lwjgl.PointerBuffer;
import org.lwjgl.sdl.SDLClipboard;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_ClipboardCleanupCallback;
import org.lwjgl.sdl.SDL_ClipboardDataCallback;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

/**
 * Copies screenshots through SDL, the library Minecraft 26.3 uses for its own clipboard.
 * Java's AWT clipboard can't be used: the game runs with java.awt.headless=true, so it always throws.
 */
public final class ScreenshotClipboard {
    // SDL puts a BMP on the Windows clipboard as a bitmap, which every program can paste.
    // Other systems get a PNG.
    private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");

    // SDL keeps a pointer to a block of native memory until the clipboard changes: the size of the image, then its bytes.
    private static final int HEADER = Long.BYTES;
    private static SDL_ClipboardDataCallback reader;
    private static SDL_ClipboardCleanupCallback cleaner;

    private ScreenshotClipboard() {
    }

    public static void copy(NativeImage image) {
        if (!VisualSettings.get("autoCopyScreenshot")) {
            return;
        }
        try {
            int width = image.getWidth();
            int height = image.getHeight();
            if (width <= 0 || height <= 0 || (long) width * height > 120000000L) {
                return;
            }
            // The game closes the image once it is saved, so take the pixels now and encode them off the render thread.
            int[] argb = image.getPixels();
            Thread thread = new Thread(() -> {
                try {
                    byte[] bytes = WINDOWS ? bmp(argb, width, height) : png(argb, width, height);
                    // SDL's clipboard may only be used from the main thread.
                    Minecraft.getInstance().execute(() -> put(bytes));
                } catch (Throwable throwable) {
                    System.err.println("[hael9] Screenshot could not be encoded for the clipboard: " + throwable);
                }
            }, "hael9-screenshot-clipboard");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable throwable) {
            System.err.println("[hael9] Screenshot pixels could not be read: " + throwable);
        }
    }

    private static void put(byte[] bytes) {
        try {
            if (!put(bytes, WINDOWS ? "image/bmp" : "image/png")) {
                System.err.println("[hael9] Screenshot could not be copied: " + SDLError.SDL_GetError());
            }
        } catch (Throwable throwable) {
            System.err.println("[hael9] Screenshot clipboard unavailable: " + throwable);
        }
    }

    static boolean put(byte[] bytes, String mimeType) {
        if (reader == null) {
            reader = SDL_ClipboardDataCallback.create((block, type, size) -> {
                MemoryUtil.memPutAddress(size, MemoryUtil.memGetLong(block));
                return block + HEADER;
            });
            cleaner = SDL_ClipboardCleanupCallback.create(MemoryUtil::nmemFree);
        }
        long block = MemoryUtil.nmemAllocChecked(HEADER + (long) bytes.length);
        MemoryUtil.memPutLong(block, bytes.length);
        MemoryUtil.memByteBuffer(block + HEADER, bytes.length).put(bytes);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer types = stack.pointers(stack.UTF8(mimeType));
            // SDL frees the block through the cleaner, also when this fails.
            return SDLClipboard.SDL_SetClipboardData(reader, cleaner, block, types);
        }
    }

    static byte[] png(int[] argb, int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, width, height, argb, 0, width);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "png", out)) {
            throw new IOException("no PNG writer");
        }
        return out.toByteArray();
    }

    /** A plain 24-bit BMP. SDL needs the size of the pixels to be filled in. */
    static byte[] bmp(int[] argb, int width, int height) {
        int row = (width * 3 + 3) & ~3;
        int pixels = row * height;
        ByteBuffer out = ByteBuffer.allocate(54 + pixels).order(ByteOrder.LITTLE_ENDIAN);
        out.put((byte) 'B').put((byte) 'M').putInt(54 + pixels).putInt(0).putInt(54);
        out.putInt(40).putInt(width).putInt(height).putShort((short) 1).putShort((short) 24)
                .putInt(0).putInt(pixels).putInt(2835).putInt(2835).putInt(0).putInt(0);
        byte[] bytes = out.array();
        for (int y = 0; y < height; y++) {
            // Rows go from the bottom up.
            int at = 54 + (height - 1 - y) * row;
            for (int x = 0; x < width; x++) {
                int color = argb[y * width + x];
                bytes[at++] = (byte) color;
                bytes[at++] = (byte) (color >> 8);
                bytes[at++] = (byte) (color >> 16);
            }
        }
        return bytes;
    }
}
