// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import de.mossgrabers.TestFramework;

import com.bitwig.extension.controller.api.Clip;
import com.bitwig.extension.controller.api.ClipLauncherSlotBank;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.Track;
import com.bitwig.extension.controller.api.TrackBank;


/**
 * Test module for the cursor clip.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class CursorClipModule extends TestModule
{
    private static final String    TAG_TIME_START             = "001:01:01:00";

    private static final int       NUM_TRACKS                 = 2;

    private static final Double [] COLOR_BLUE                 =
    {
        Double.valueOf (0.0),
        Double.valueOf (0.6000000238418579),
        Double.valueOf (0.8509804010391235)
    };

    private static final Double [] COLOR_PINK                 =
    {
        Double.valueOf (0.8509804010391235),
        Double.valueOf (0.21960784494876862),
        Double.valueOf (0.4431372582912445)
    };

    private static final String [] LAUNCH_QUANTIZATION_VALUES =
    {
        "default",
        "none",
        "8",
        "4",
        "2",
        "1",
        "1/2",
        "1/4",
        "1/8",
        "1/16"
    };

    private static final String [] LAUNCH_MODE_VALUES         =
    {
        "default",
        "from_start",
        "continue_or_from_start",
        "continue_or_synced",
        "synced"
    };


    /**
     * Constructor.
     */
    public CursorClipModule ()
    {
        super ("Cursor Clip");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final Clip clip = host.createLauncherCursorClip (8, 8);
        tf.assertNotNull ("Clip not created.", clip);

        final TrackBank trackBank = host.createTrackBank (NUM_TRACKS, 0, 3);
        tf.assertNotNull ("TrackBank not created.", trackBank);

        // Make sure that the first slot is selected for testing
        tf.scheduleFunction (() -> {
            final Track track = trackBank.getItemAt (0);
            track.selectInEditor ();
            track.selectInMixer ();
            final ClipLauncherSlotBank slotBank = track.clipLauncherSlotBank ();
            slotBank.select (0);
            slotBank.showInEditor (0);
            clip.scrollToKey (36);
        });

        tf.testBooleanValue ("clip.exists", clip.exists (), Boolean.TRUE);
        tf.testBooleanValue ("clip.canScrollKeysUp", clip.canScrollKeysUp (), Boolean.TRUE);
        tf.testBooleanValue ("clip.canScrollKeysDown", clip.canScrollKeysDown (), Boolean.TRUE);
        tf.testBooleanValue ("clip.canScrollStepsBackwards", clip.canScrollStepsBackwards (), Boolean.FALSE);
        tf.testBooleanValue ("clip.canScrollStepsForwards", clip.canScrollStepsForwards (), Boolean.TRUE);
        tf.testIntegerValue ("clip.playingStep", clip.playingStep (), Integer.valueOf (-1));
        tf.testSettableBooleanValue ("clip.getShuffle", clip.getShuffle (), Boolean.FALSE, null, null);
        tf.testSettableRangedValue ("clip.getAccent", clip.getAccent (), Double.valueOf (0.5), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.6), "0.00 %");
        tf.testSettableBeatTimeValue ("clip.getPlayStart", clip.getPlayStart (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (1.0), TAG_TIME_START);
        // While the clip loops, the play stop is the end of the loop and can't be moved
        tf.testSettableBeatTimeValue ("clip.getPlayStop", clip.getPlayStop (), Double.valueOf (4.0), Double.valueOf (4.0), Double.valueOf (4.0), Double.valueOf (4.0), "002:01:01:00");
        tf.testSettableBooleanValue ("clip.isLoopEnabled", clip.isLoopEnabled (), Boolean.TRUE, null, null);
        tf.testSettableBeatTimeValue ("clip.getLoopStart", clip.getLoopStart (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (10.0), TAG_TIME_START);
        tf.testSettableBeatTimeValue ("clip.getLoopLength", clip.getLoopLength (), Double.valueOf (4.0), Double.valueOf (1.0), Double.valueOf (4.0), Double.valueOf (10.0), "001:00:00:00");
        tf.testSettableColorValue ("clip.color", clip.color (), COLOR_BLUE, COLOR_PINK);
        tf.testStringValue ("clip.getTrack.name", clip.getTrack ().name (), "Polysynth");

        // API 8
        tf.testSettableEnumValue ("clip.launchQuantization", clip.launchQuantization (), LAUNCH_QUANTIZATION_VALUES, LAUNCH_QUANTIZATION_VALUES[0]);
        tf.testSettableBooleanValue ("clip.useLoopStartAsQuantizationReference", clip.useLoopStartAsQuantizationReference ());

        // API 9 / available values did change with API 18
        tf.testEnumValue ("clip.launchMode", clip.launchMode (), LAUNCH_MODE_VALUES, LAUNCH_MODE_VALUES[0], LAUNCH_MODE_VALUES[1], LAUNCH_MODE_VALUES[2]);

        // Scroll the steps of the 1 bar clip, the window shows 8 of its 16 steps
        registerScrollStepsTests (tf, host, "clip", clip);

        // The arranger cursor clip follows the clip selected in the arranger, the project contains
        // a
        // clip on the Polysynth track which needs to be selected
        final Clip arrangerClip = host.createArrangerCursorClip (8, 8);
        tf.assertNotNull ("Arranger clip not created.", arrangerClip);

        tf.testBooleanValue ("arrangerClip.exists", arrangerClip.exists (), Boolean.TRUE);
        tf.testStringValue ("arrangerClip.getTrack.name", arrangerClip.getTrack ().name (), "Polysynth");
        tf.testBooleanValue ("arrangerClip.canScrollStepsForwards", arrangerClip.canScrollStepsForwards (), Boolean.TRUE);
        tf.testSettableRangedValue ("arrangerClip.getAccent", arrangerClip.getAccent (), Double.valueOf (0.5), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.6));
        tf.testSettableBeatTimeValue ("arrangerClip.getPlayStart", arrangerClip.getPlayStart (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (1.0), TAG_TIME_START);
        // While the clip loops, the play stop is the end of the loop and can't be moved
        tf.testSettableBeatTimeValue ("arrangerClip.getPlayStop", arrangerClip.getPlayStop (), Double.valueOf (4.0), Double.valueOf (4.0), Double.valueOf (4.0), Double.valueOf (4.0), "002:01:01:00");
        tf.testSettableBooleanValue ("arrangerClip.isLoopEnabled", arrangerClip.isLoopEnabled (), Boolean.TRUE, null, null);
        tf.testSettableBeatTimeValue ("arrangerClip.getLoopStart", arrangerClip.getLoopStart (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (2.0), TAG_TIME_START);
        tf.testSettableBeatTimeValue ("arrangerClip.getLoopLength", arrangerClip.getLoopLength (), Double.valueOf (4.0), Double.valueOf (1.0), Double.valueOf (4.0), Double.valueOf (2.0), "001:00:00:00");
        tf.testSettableColorValue ("arrangerClip.color", arrangerClip.color (), COLOR_BLUE, COLOR_PINK);

        // Scroll the steps of the 1 bar clip, the window shows 8 of its 16 steps
        registerScrollStepsTests (tf, host, "arrangerClip", arrangerClip);

        return true;
    }


    private static void registerScrollStepsTests (final TestFramework tf, final ControllerHost host, final String clipName, final Clip clip)
    {
        clip.canScrollStepsBackwards ().markInterested ();
        clip.canScrollStepsForwards ().markInterested ();
        host.scheduleTask (() -> delayedScrollStepsTests (tf, clipName, clip), TestFramework.ANSWER_DELAY);
    }


    private static void delayedScrollStepsTests (final TestFramework tf, final String clipName, final Clip clip)
    {
        tf.scheduleFunction (() -> {
            tf.logTestName (clipName + ".scrollSteps");
            clip.setStepSize (0.25);
            clip.scrollToStep (0);
        });

        tf.scheduleFunction (clip::scrollStepsStepForward);
        tf.scheduleFunction (() -> assertScrollSteps (tf, clipName, clip, "step forward", Boolean.TRUE, Boolean.TRUE));
        tf.scheduleFunction (clip::scrollStepsStepBackwards);
        tf.scheduleFunction (() -> assertScrollSteps (tf, clipName, clip, "step backwards", Boolean.FALSE, Boolean.TRUE));
        tf.scheduleFunction (clip::scrollStepsPageForward);
        tf.scheduleFunction (() -> assertScrollSteps (tf, clipName, clip, "page forward", Boolean.TRUE, Boolean.FALSE));
        tf.scheduleFunction (clip::scrollStepsPageBackwards);
        tf.scheduleFunction (() -> assertScrollSteps (tf, clipName, clip, "page backwards", Boolean.FALSE, Boolean.TRUE));
    }


    private static void assertScrollSteps (final TestFramework tf, final String clipName, final Clip clip, final String action, final Boolean backwards, final Boolean forwards)
    {
        tf.assertEquals (clipName + ".canScrollStepsBackwards after " + action, backwards, Boolean.valueOf (clip.canScrollStepsBackwards ().get ()));
        tf.assertEquals (clipName + ".canScrollStepsForwards after " + action, forwards, Boolean.valueOf (clip.canScrollStepsForwards ().get ()));
    }
}
