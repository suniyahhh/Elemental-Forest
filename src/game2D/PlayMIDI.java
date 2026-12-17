package game2D;

import java.io.*;
import javax.sound.midi.*;

public class PlayMIDI extends Thread {
	
	String filename;	// The name of the file to play
	float tempo;		// The tempo of the file
	boolean a,b,c,d;	// Boolean values for the tracks
	Sequencer seq;		// The sequencer
	
	/**
	 * The Constructor
	 * 
	 * @param fname		The filename of the MIDI track
	 * @param temp		The tempo/speed
	 * @param a			The boolean value for track 1
	 * @param b			The boolean value for track 2
	 * @param c			The boolean value for track 3
	 * @param d			The boolean value for track 4
	 */
	public PlayMIDI(String fname, float temp, boolean a, boolean b, boolean c, boolean d) {
		this.filename = fname;
		this.tempo = temp;
		this.a = a;
		this.b = b;
		this.c = c;
		this.d = d;
	}	
	
	/**
	 * The overriding run method to start the thread to play the music
	 */
	public void run() {
		// Get a reference to the MIDI data stored in the file
		Sequence score;
		try {
			score = MidiSystem.getSequence(new File(filename));
			// Get a reference to a sequencer that will play it
			seq = MidiSystem.getSequencer();
			// Open the sequencer and play the sequence (score)
			seq.open();
			seq.setSequence(score);
			
			// Set the tempo
			seq.setTempoFactor(tempo);
			
			// Set the tracks
			seq.setTrackSolo(1, a);
			seq.setTrackSolo(2, b);
			seq.setTrackSolo(3, c);
			seq.setTrackSolo(4, d);
			
			// Set to infinite loop
			seq.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
			seq.start();
			
			
		} catch (MidiUnavailableException | InvalidMidiDataException  | IOException  e) {
			e.printStackTrace();
		} 			
	}	
	
	/**
     * Stop music and close sequencer
     */
    public void stopMIDI() {
        if (seq != null && seq.isOpen()) {
        	seq.stop();
        	seq.close();
        }
    }
    
}

