package code;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class SpriteSheet {
	private static final BufferedImageLoader LOADER = new BufferedImageLoader();
	/*
	 * Each unit used to cut its animation frames out of the sheet again when it
	 * spawned. Keep the frames around so spawning only has to build the Animation
	 * objects.
	 */
	private static final Map<String, BufferedImage> FRAME_CACHE = new HashMap<String, BufferedImage>();

	private BufferedImage Sprite_Sheet; // Image
	private int tileSize = 64; // Sprite Size
	private String sheetPath; // Used as part of the frame cache key

	public SpriteSheet(int tileSize) {
		this.tileSize = tileSize;
	}

	public BufferedImage loadSprite(String path) { // Load SpriteSheet
		this.sheetPath = path;
		// Images are cached by BufferedImageLoader, so the sheet is shared.
		Sprite_Sheet = LOADER.loadImage(path);
		return Sprite_Sheet;
	}

	public BufferedImage grabImage(int col, int row) { // Get Sprite from SpriteSheet
		if (Sprite_Sheet == null) {
			return null;
		}

		String key = sheetPath + "#" + tileSize + "#" + col + "," + row;
		synchronized (FRAME_CACHE) {
			BufferedImage cached = FRAME_CACHE.get(key);
			if (cached != null) {
				return cached;
			}
		}

		BufferedImage frame = Sprite_Sheet.getSubimage(col * tileSize, row * tileSize, tileSize, tileSize);
		synchronized (FRAME_CACHE) {
			FRAME_CACHE.put(key, frame);
		}
		return frame;
	}
}
