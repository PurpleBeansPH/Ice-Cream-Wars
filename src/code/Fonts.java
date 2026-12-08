package code;

import java.awt.Font;

/*
 * Units used to build a new Font for every HP label on every frame. Creating and
 * setting thousands of Font objects per second caused periodic render hitches.
 * Reuse a handful of shared, immutable instances instead.
 */
public final class Fonts {
	public static final Font HP = new Font("tahoma", Font.BOLD, 10);
	public static final Font TOWER_HP = new Font("tahoma", Font.BOLD, 20);
	public static final Font DISPLAY = new Font("tahoma", Font.BOLD, 30);
	public static final Font MENU_TITLE = new Font("tahoma", Font.BOLD, 50);
	public static final Font MENU_BUTTON = new Font("tahoma", Font.BOLD, 25);
	public static final Font GAME_OVER = new Font("arial", Font.BOLD, 80);

	private Fonts() {
	}
}
