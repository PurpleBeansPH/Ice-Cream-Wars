package code;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;

public class Sound {
	/*
	 * Every unit used to open its own audio Clip, and clips were never closed.
	 * After a minute or two the mixer ran out of lines, clip became null, and the
	 * next sound.loop() threw a NullPointerException that killed the game thread.
	 *
	 * Clips are now cached by path so the same sound file only ever uses one line.
	 */
	private static final Map<String, Clip> CLIPS = new HashMap<String, Clip>();

	private Clip clip; // Clip or sound itself

	public Sound(String wav) {
		this.clip = getClip(wav);
	}

	private static synchronized Clip getClip(String path) {
		if (CLIPS.containsKey(path)) {
			return CLIPS.get(path);
		}

		Clip clip = null;
		try (InputStream raw = open(path);
				AudioInputStream stream = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
			AudioFormat format = stream.getFormat();
			DataLine.Info info = new DataLine.Info(Clip.class, format);
			if (AudioSystem.isLineSupported(info)) {
				clip = (Clip) AudioSystem.getLine(info);
				clip.open(stream);
			} else {
				System.err.println("Audio line not supported for: " + path);
			}
		} catch (Exception e) {
			System.err.println("Could not load sound: " + path);
			e.printStackTrace();
		}

		// Cache null too, so a missing sound does not retry every spawn.
		CLIPS.put(path, clip);
		return clip;
	}

	private static InputStream open(String path) throws Exception {
		// Load from the classpath first so sounds work from inside the jar.
		InputStream stream = Sound.class.getClassLoader().getResourceAsStream(path);
		if (stream != null) {
			return stream;
		}
		// Fallback for running from an IDE with the res/ folder on disk.
		return new java.io.FileInputStream(path);
	}

	public void play() {
		if (clip != null) {
			clip.start();
		}
	}

	public void continuous() {
		if (clip != null) {
			clip.loop(Clip.LOOP_CONTINUOUSLY);
		}
	}

	public void loop(int a) {
		if (clip != null) {
			clip.loop(a);
		}
	}

	public void stop() {
		if (clip != null) {
			clip.stop();
		}
	}
}
