package code;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/*
 *  This is Class is used for any game object from Units, Building, projectile and many more.
 */
public abstract class GameObject {
	/*
	 * The game simulates at a fixed 60 ticks/sec, but renders much faster so that
	 * high-refresh displays get fresh positions instead of holding one 60 FPS
	 * frame for 2-3 refreshes (which looks like judder). Every object remembers
	 * where it was on the previous tick and draws itself between the two.
	 */
	protected static float interpolation = 1f;
	protected int prevX, prevY;

	protected int x, y; // X and Y to get position on window
	protected ID id; // To see if enemy object or player object
	protected int velX, velY; // Movement of Object
	protected int health; // Health of object
	private final AffineTransform drawTransform = new AffineTransform();

	public GameObject(int x, int y, ID id) {
		this.x = x;
		this.y = y;
		this.prevX = x;
		this.prevY = y;
		this.id = id;
	}

	public void savePreviousPosition() {
		prevX = x;
		prevY = y;
	}

	public static void setInterpolation(float value) {
		interpolation = value;
	}

	public float getRenderX() {
		return prevX + (x - prevX) * interpolation;
	}

	public float getRenderY() {
		return prevY + (y - prevY) * interpolation;
	}

	/*
	 * Draw a sprite at its interpolated (sub-pixel) position. Drawing through a
	 * transform is what allows motion to advance on every screen refresh instead
	 * of only on every 60 Hz game tick.
	 */
	protected void drawSprite(Graphics g, BufferedImage image) {
		if (image == null) {
			return;
		}
		drawTransform.setToTranslation(getRenderX(), getRenderY());
		((Graphics2D) g).drawImage(image, drawTransform, null);
	}

	public abstract void tick();

	public abstract void render(Graphics g);

	public abstract Rectangle getBounds();

	public void setX(int x) {
		this.x = x;
	}

	public void setY(int y) {
		this.y = y;
	}

	public int getX() {
		return this.x;
	}

	public int getY() {
		return this.y;
	}

	public void setId(ID id) {
		this.id = id;
	}

	public ID getId() {
		return this.id;
	}

	public void setVelX(int velX) {
		this.velX = velX;
	}

	public void setVelY(int velY) {
		this.velY = velY;
	}

	public int velX() {
		return this.velX;
	}

	public int velY() {
		return this.velY;
	}

	public int getHealth() {
		return health;
	}

	public void setHealth(int health) {
		this.health = health;
	}
}
