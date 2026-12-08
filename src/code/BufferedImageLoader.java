package code;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

public class BufferedImageLoader {
	public BufferedImage loadImage(String path) {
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
