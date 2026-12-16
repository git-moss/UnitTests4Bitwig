// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import de.mossgrabers.TestFramework;

import com.bitwig.extension.controller.api.Clip;
import com.bitwig.extension.controller.api.ClipLauncherSlotBank;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.NoteStep;
import com.bitwig.extension.controller.api.Track;
import com.bitwig.extension.controller.api.TrackBank;

import java.util.Map;
import java.util.TreeMap;


/**
 * Module tests for the note access (sequencer) of a clip. Uses the arranger clip "DrummerboyArr",
 * which needs to be selected in the arranger, and the launcher clip "Drummerboy" in the first slot
 * of the first track, which gets selected by the test. Both clips contain the same notes.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class NoteClipModule extends TestModule
{
    private static final int       NUM_STEPS      = 16;
    private static final int       NUM_KEYS       = 128;

    // The notes in the arranger clip (step, key, duration): 4 notes, 6 sustained steps
    private static final int []    NOTE_STEPS     =
    {
        0,
        4,
        8,
        12
    };
    private static final int []    NOTE_KEYS      =
    {
        60,
        49,
        57,
        60
    };
    private static final double [] NOTE_DURATIONS =
    {
        0.25,
        0.5,
        0.75,
        1.0
    };
    private static final int       NUM_NOTE_STEPS = 10;
    private static final double    NOTE_VELOCITY  = 100.0 / 127.0;

    // The position of the note to set for testing, it must be empty
    private static final int       TEST_STEP      = 2;
    private static final int       TEST_KEY       = 64;


    /**
     * Constructor.
     */
    public NoteClipModule ()
    {
        super ("Note Clip");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        // Test the note access (sequencer) of the arranger and launcher clip. The window covers 16
        // steps of 1/16 (= 1 bar) and all 128 keys
        final Clip arrangerClip = host.createArrangerCursorClip (NUM_STEPS, NUM_KEYS);
        tf.assertNotNull ("Arranger clip not created.", arrangerClip);
        final Map<String, NoteData> arrangerNotes = observeNotes (arrangerClip);
        final Clip launcherClip = host.createLauncherCursorClip (NUM_STEPS, NUM_KEYS);
        tf.assertNotNull ("Launcher clip not created.", launcherClip);
        final Map<String, NoteData> launcherNotes = observeNotes (launcherClip);

        final TrackBank trackBank = host.createTrackBank (1, 0, 1);
        tf.assertNotNull ("Track bank not created.", trackBank);

        // The arranger clip is tested first, since selecting the launcher clip might change the
        // selection in the arranger
        host.scheduleTask (() -> delayedNoteTests (tf, "arrangerClip.notes", arrangerClip, arrangerNotes), TestFramework.ANSWER_DELAY);

        // Select the first slot of the first track for the launcher clip
        host.scheduleTask (() -> tf.scheduleFunction (() -> {
            final Track track = trackBank.getItemAt (0);
            track.selectInEditor ();
            final ClipLauncherSlotBank slotBank = track.clipLauncherSlotBank ();
            slotBank.select (0);
            slotBank.showInEditor (0);
        }), TestFramework.ANSWER_DELAY);
        host.scheduleTask (() -> delayedNoteTests (tf, "launcherClip.notes", launcherClip, launcherNotes), TestFramework.ANSWER_DELAY);

        return true;
    }


    private static Map<String, NoteData> observeNotes (final Clip clip)
    {
        final Map<String, NoteData> notes = new TreeMap<> ();
        clip.addNoteStepObserver (noteStep -> {
            final String key = createNoteKey (noteStep.x (), noteStep.y ());
            if (noteStep.state () == NoteStep.State.Empty)
                notes.remove (key);
            else
                notes.put (key, new NoteData (noteStep));
        });
        return notes;
    }


    private static void delayedNoteTests (final TestFramework tf, final String testName, final Clip noteClip, final Map<String, NoteData> notes)
    {
        tf.scheduleFunction (() -> {
            tf.logTestName (testName);
            noteClip.setStepSize (0.25);
            noteClip.scrollToStep (0);
            noteClip.scrollToKey (0);
        });

        // Read the notes of the clip
        tf.scheduleFunction (() -> {
            tf.assertEquals ("Number of note steps", Integer.valueOf (NUM_NOTE_STEPS), Integer.valueOf (notes.size ()));
            for (int i = 0; i < NOTE_STEPS.length; i++)
                assertNote ("Note " + i, tf, notes, NOTE_STEPS[i], NOTE_KEYS[i], NOTE_VELOCITY, NOTE_DURATIONS[i]);
        });

        // Set a new note, change its velocity and clear it again
        tf.scheduleFunction (() -> noteClip.setStep (0, TEST_STEP, TEST_KEY, 127, 0.25));
        tf.scheduleFunction (() -> assertNote ("Set note", tf, notes, TEST_STEP, TEST_KEY, 1.0, 0.25));
        tf.scheduleFunction (() -> noteClip.getStep (0, TEST_STEP, TEST_KEY).setVelocity (0.5));
        tf.scheduleFunction (() -> {
            assertNote ("Note velocity", tf, notes, TEST_STEP, TEST_KEY, 0.5, 0.25);
            tf.assertEquals ("Note velocity (getStep)", Double.valueOf (0.5), Double.valueOf (noteClip.getStep (0, TEST_STEP, TEST_KEY).velocity ()));
        });
        // Scrolling the window away and back lets Bitwig report all steps again with their current
        // values, which shows if the velocity change was really applied
        tf.scheduleFunction (() -> noteClip.scrollToKey (1));
        tf.scheduleFunction (() -> noteClip.scrollToKey (0));
        tf.scheduleFunction (() -> assertNote ("Note velocity (after scrolling)", tf, notes, TEST_STEP, TEST_KEY, 0.5, 0.25));
        tf.scheduleFunction (() -> noteClip.clearStep (0, TEST_STEP, TEST_KEY));
        tf.scheduleFunction (() -> {
            tf.assertEquals ("Cleared note exists", Boolean.FALSE, Boolean.valueOf (notes.containsKey (createNoteKey (TEST_STEP, TEST_KEY))));
            tf.assertEquals ("Number of note steps after clear", Integer.valueOf (NUM_NOTE_STEPS), Integer.valueOf (notes.size ()));
        });
    }


    private static void assertNote (final String name, final TestFramework tf, final Map<String, NoteData> notes, final int step, final int key, final double velocity, final double duration)
    {
        final NoteData note = notes.get (createNoteKey (step, key));
        final String noteName = name + " (step " + step + ", key " + key + ")";
        if (note == null)
        {
            tf.assertEquals (noteName + " state", "NoteOn", "Empty");
            return;
        }
        tf.assertEquals (noteName + " state", "NoteOn", note.state);
        tf.assertEquals (noteName + " channel", Integer.valueOf (0), Integer.valueOf (note.channel));
        tf.assertEquals (noteName + " velocity", Double.valueOf (velocity), Double.valueOf (note.velocity));
        tf.assertEquals (noteName + " duration", Double.valueOf (duration), Double.valueOf (note.duration));
    }


    private static String createNoteKey (final int step, final int key)
    {
        return step + ":" + key;
    }


    /**
     * The data of a note step, copied when it is reported.
     */
    private static class NoteData
    {
        final String state;
        final int    channel;
        final double velocity;
        final double duration;


        NoteData (final NoteStep noteStep)
        {
            this.state = noteStep.state ().name ();
            this.channel = noteStep.channel ();
            this.velocity = noteStep.velocity ();
            this.duration = noteStep.duration ();
        }
    }
}
