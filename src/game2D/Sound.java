package game2D;

import java.io.*;
import javax.sound.sampled.*;

public class Sound extends Thread {

	String filename;	// The name of the file to play
	boolean finished;	// A flag showing that the thread has finished
	boolean filter;		// To use pitch filter or not (default value no filter)
	
	/**
	 * The constructor
	 * @param fname		The filename of the sound file
	 */
	public Sound(String fname) {
		filename = fname;
		finished = false;
		filter = false;
	}
	
	/**
	 * Constructor with additional parameter to apply the filter 
	 * @param fname		The filename of sound file
	 * @param fil		True = filter needed, False = no filter needed
	 */
	public Sound(String fname, boolean fil) {
		filename = fname;
		finished = false;
		filter = fil;
	}

	/**
	 * run will play the actual sound but you should not call it directly.
	 * The 'start' method of sound object is called. 'run' will
	 * eventually be called by 'start' when it has been scheduled by
	 * the process scheduler.
	 */
	public void run() {
		try {
			AudioInputStream f = null;
			File file = new File(filename);
			AudioInputStream stream = AudioSystem.getAudioInputStream(file);
			AudioFormat	format = stream.getFormat();
			if (filter) {
				FadeInFilter filtered = new FadeInFilter(stream);
				f = new AudioInputStream(filtered,format,stream.getFrameLength());
			}
			DataLine.Info info = new DataLine.Info(Clip.class, format);
			Clip clip = (Clip)AudioSystem.getLine(info);
			// Open relevant stream (filtered/unfiltered)
			if (filter)
				clip.open(f);
			else
				clip.open(stream);
			clip.start();			
			Thread.sleep(100);
			while (clip.isRunning()) { Thread.sleep(100); }
			clip.close();
		}
		catch (Exception e) {	}
		finished = true;

	}
}
