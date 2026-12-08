package code;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

public class SpriteSheet {
	private BufferedImage Sprite_Sheet; // Image
	private int tileSize = 64; // Sprite Size

	public SpriteSheet(int tileSize) {
		this.tileSize = tileSize;
	}

	public BufferedImage loadSprite(String path) { // Load SpriteSheet
		// Load from the classpath first so sprites work from inside the jar.
		try (InputStream stream = SpriteSheet.class.getClassLoader().getResourceAsStream(path)) {
			if (stream != null) {
				Sprite_Sheet = ImageIO.read(stream);
				return Sprite_Sheet;
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Fallback for running from an IDE with the res/ folder on disk.
		try {
			Sprite_Sheet = ImageIO.read(new File(path));
		} catch (IOException e) {
			System.err.println("Could not load sprite sheet: " + path);
			e.printStackTrace();
		}
		return Sprite_Sheet;
	}

	public BufferedImage grabImage(int col, int row) { // Get Sprite from SpriteSheet
		return Sprite_Sheet.getSubimage(col * tileSize, row * tileSize, tileSize, tileSize);
	}
}
