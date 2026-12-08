package code;

import java.awt.Canvas;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.util.concurrent.locks.LockSupport;

public class Game extends Canvas implements Runnable {
	private static final long serialVersionUID = 1L;
	public static final int WIDTH = 1280, HEIGHT = 720; // Display Size
	private Thread thread; // Thread
	private boolean running = false; // is the thread running?
	private Handler handler; // Handler Class
	private AI ai; // Ai Class
	private Player player; // Player Class
	private Display display; // Display Class
	private Menu menu; // Menu Class
	private GameOver gameOver; // GameOver Class
	private Sound sound; // Sound Class
	private BufferedImage graphic; // store Background image

	/*
	 * Decode every image the game uses while the window is still loading. Doing
	 * this on first use caused a hitch on the first spawn of each unit type (and
	 * on the first arrow/mage shot).
	 */
	private static final String[] IMAGE_FILES = {
		"res/Ice_Cream_Wars_Stage_Draft.png",
		"res/UI.png",
		"res/Portrait.png",
		"res/Portrait_Cooldown.png",
		"res/Player_Tower.png",
		"res/Enemy_Tower.png",
		"res/Soldier_Walk.png",
		"res/Soldier_Attack.png",
		"res/ESoldier_Walk.png",
		"res/ESoldier_Attack.png",
		"res/Archer_Walk.png",
		"res/Archer_Attack.png",
		"res/EArcher_Walk.png",
		"res/EArcher_Attack.png",
		"res/Mage_Walk.png",
		"res/Mage_Attack.png",
		"res/EMage_Walk.png",
		"res/EMage_Attack.png",
		"res/Berserker_Walk.png",
		"res/Berserker_Attack.png",
		"res/EBerserker_Walk.png",
		"res/EBerserker_Attack.png",
		"res/Dragonslayer_Walk.png",
		"res/Dragonslayer_Attack.png",
		"res/EDragonslayer_Walk.png",
		"res/EDragonslayer_Attack.png",
		"res/Arrow.png",
		"res/EArrow.png",
		"res/FireBall.png",
		"res/EFireBall.png"
	};

	public enum STATE { // State of game
		Menu, Game, GameOver;
	}

	public STATE gameState = STATE.Menu; // What is State is on

	public Game() {
		// First Load 
		handler = new Handler();
		display = new Display();
		
		player = new Player(handler, display); // Make Player Object
		this.addKeyListener(player);
		ai = new AI(handler, display); // Make ai Object
		menu = new Menu(this, handler); // Make menu Object
		this.addMouseListener(menu);
		gameOver = new GameOver(this); // Make gameOver Object
		this.addMouseListener(gameOver);
		sound = new Sound("res/8bit_Loop_BackFromPurgatory.wav");  // Make sound Object
		sound.continuous();
		// Decode all images once, up front, so spawning never blocks the game loop.
		BufferedImageLoader.preload(IMAGE_FILES);
		graphic = new BufferedImageLoader().loadImage("res/Ice_Cream_Wars_Stage_Draft.png");

		new Window(WIDTH, HEIGHT, "ICE CREAM WARS", this); // Make window(JFrame)
	}
	/*
	 * Thread start
	 */
	public synchronized void start() {
		thread = new Thread(this);
		running = true;
		thread.start();
	}
	/*
	 * Thread stop
	 */
	public synchronized void stop() {
		running = false;
		if (Thread.currentThread() != thread) {
			try {
				thread.join();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	/*
	 * Thread Run
	 */
	public void run() {
		/*
		 * This is best part
		 * It CALLED GAME LOOP make mine job lot easier
		 * it has 2 part:
		 * TICK or TICK - First you tick anything like time, movement, logic, attacks, animations 
		 * RENDER or TOCK - Second You Render anything like Background, GameObject, GUI, and many more thing.
		 * 
		 * rest of GAME LOOP is used to keep close to 60 ticks per second while
		 * rendering at the display refresh rate so motion stays smooth
		 * 
		 * If want more info here http://www.java-gaming.org/index.php?topic=24220.0
		 * it talks about bad GAME LOOPS and Good GAME LOOPS
		 */
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 / amountOfTicks;
		double delta = 0;
		long timer = System.currentTimeMillis();
		int frames = 0;
		/*
		 * Simulation stays at a fixed 60 ticks/sec, but rendering runs at the
		 * display's refresh rate. On a 144 Hz monitor a 60 FPS producer makes every
		 * frame last either two or three refreshes, which is visible as judder even
		 * though the FPS counter says 60. With interpolation, every refresh gets a
		 * freshly positioned sprite instead.
		 */
		GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
		int refreshRate = Math.round(device.getDisplayMode().getRefreshRate());
		if (refreshRate < 60) {
			refreshRate = 60;
		}
		// Render a little faster than the display so a freshly interpolated frame
		// is always ready before the next refresh, even with timer wake-up jitter.
		final long maxFrameNanos = 1000000000L / (refreshRate + 10);
		while (running) {
			long frameStart = System.nanoTime();
			delta += (frameStart - lastTime) / ns;
			lastTime = frameStart;

			// If the process stalled (GC, window drag, loading), don't try to catch
			// up dozens of ticks at once. That burst of ticks is what turns a small
			// hitch into a long freeze.
			if (delta > 5) {
				delta = 5;
			}

			while (delta >= 1) {
				tick(); // Calls Tick Part
				delta--;
			}
			if (running) {
				// The leftover fraction of a tick tells the renderer how far to
				// interpolate between the previous and current tick positions.
				render((float) delta); // Calls Render Part
				frames++;
			}
			if (System.currentTimeMillis() - timer > 1000) {
				timer += 1000;
				System.out.println("FPS: " + frames);
				frames = 0;
			}

			long remaining = maxFrameNanos - (System.nanoTime() - frameStart);
			if (remaining > 0) {
				LockSupport.parkNanos(remaining);
			}
		}
		stop();
	}
	/*
	 * This is Tick Part of Game Loop
	 * this is used tick all game object, change gold values, and others things, checking if click buttons, and more thing.
	 */
	public void tick() {
		handler.tick();
		if (handler.gameOver == 1) {
			gameState = STATE.GameOver;
		}
		if (gameState == STATE.Game) {
			display.tick();
			ai.tick();
			player.tick();
		} else if (gameState == STATE.Menu) {
			menu.tick();
		} else if (gameState == STATE.GameOver) {
			gameOver.tick();
		}
	}
	
	/*
	 * This is Render part of Game Loop
	 * This is used render anything like Game Object, Buttons, Display.
	 */
	public void render(float interpolation) {
		BufferStrategy bs = this.getBufferStrategy();
		if (bs == null) {
			this.createBufferStrategy(3);
			return;
		}
		GameObject.setInterpolation(interpolation);
		Graphics g = bs.getDrawGraphics();
		Graphics2D g2 = (Graphics2D) g;
		// Sprites are drawn at sub-pixel positions while moving, so let Java2D
		// blend the one-pixel offset instead of snapping back to whole pixels.
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		if (graphic != null) {
			g2.drawImage(graphic, 0, 0, null);
		}
		handler.render(g);
		if (gameState == STATE.Game) {
			display.render(g);
		} else if (gameState == STATE.Menu) {
			menu.render(g);
		} else if (gameState == STATE.GameOver) {
			gameOver.render(g);
		}
		g.dispose();
		bs.show();
	}

	public static void main(String[] args) {
		new Game();
	}
}