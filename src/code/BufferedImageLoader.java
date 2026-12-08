package code;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

public class BufferedImageLoader {
	/*
	 * Decoding a PNG with ImageIO takes a few milliseconds. Units and arrows used
	 * to decode their sprites again every time they spawned, which showed up as a
	 * lag spike whenever a wave spawned or a volley of arrows was fired. Cache the
	 * decoded image per path so each file is only read once.
	 */
	private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();

	public BufferedImage loadImage(String path) {
		synchronized (CACHE) {
			if (CACHE.containsKey(path)) {
				return CACHE.get(path);
			}
		}

		BufferedImage image = readImage(path);

		synchronized (CACHE) {
			// Cache null too, so a missing file is not retried on every spawn.
			CACHE.put(path, image);
		}
		return image;
	}

	/*
	 * Decode images while the game is still loading, instead of on the frame where
	 * the first unit that needs them spawns.
	 */
	public static void preload(String... paths) {
		BufferedImageLoader loader = new BufferedImageLoader();
		for (String path : paths) {
			loader.loadImage(path);
		}
	}

	private BufferedImage readImage(String path) {
		// Load from the classpath first so images work from inside the jar.
		try (InputStream stream = BufferedImageLoader.class.getClassLoader().getResourceAsStream(path)) {
			if (stream != null) {
				return ImageIO.read(stream);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Fallback for running from an IDE with the res/ folder on disk.
		try {
			return ImageIO.read(new File(path));
		} catch (IOException e) {
			System.err.println("Could not load image: " + path);
			e.printStackTrace();
		}
		return null;
	}
}
