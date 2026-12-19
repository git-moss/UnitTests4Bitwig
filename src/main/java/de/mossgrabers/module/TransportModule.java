// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import java.util.Set;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.SettableRangedValue;
import com.bitwig.extension.controller.api.TimeSignatureValue;
import com.bitwig.extension.controller.api.Transport;

import de.mossgrabers.TestFramework;


/**
 * Module tests for the Transport class.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class TransportModule extends TestModule
{
    private static final String      TAG_TIME_START             = "001:01:01:00";

    private static final String []   LAUNCH_QUANTIZATION_VALUES =
    {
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

    private static final String []   ROOT_KEYS                  =
    {
        "C",
        "C♯ / D♭",
        "D",
        "D♯ / E♭",
        "E",
        "F",
        "F♯ / G♭",
        "G",
        "G♯ / A♭",
        "A",
        "A♯ / B♭",
        "B"
    };
    private static final String []   SCALES                     =
    {
        "Major",
        "Minor",
        "Dorian",
        "Phrygian",
        "Lydian",
        "Mixolydian",
        "Locrian",
        "Harmonic Major",
        "Harmonic Minor",
        "Overtone Scale",
        "Jazz Minor",
        "Blues Major",
        "Blues Minor",
        "Double Harmonic Major",
        "Double Harmonic Minor",
        "Whole Tone",
        "Half-diminished",
        "Diminished WH",
        "Diminished HW",
        "Major Pentatonic",
        "Minor Pentatonic",
        "Major Triad",
        "Minor Triad"
    };
    private static final Set<String> AUTOMATION_WRITE_MODE      = Set.of ("latch", "touch", "write");
    private static final Set<String> LAUNCHER_POST_REC_ACTIONS  = Set.of ("off", "play_recorded", "record_next_free_slot", "stop", "return_to_arrangement", "return_to_previous_clip", "play_random");
    private static final Set<String> PRE_ROLL                   = Set.of ("none", "one_bar", "two_bars", "four_bars");


    /**
     * Constructor.
     */
    public TransportModule ()
    {
        super ("Transport");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final Transport transport = host.createTransport ();
        tf.assertNotNull ("Transport not created.", transport);

        tf.testSettableBooleanValue ("transport.isPlaying", transport.isPlaying ());
        tf.testSettableBooleanValue ("transport.isArrangerRecordEnabled", transport.isArrangerRecordEnabled ());
        tf.testSettableBooleanValue ("transport.isArrangerOverdubEnabled", transport.isArrangerOverdubEnabled ());
        tf.testSettableBooleanValue ("transport.isClipLauncherOverdubEnabled", transport.isClipLauncherOverdubEnabled ());
        tf.testEnumValue ("transport.automationWriteMode", transport.automationWriteMode (), AUTOMATION_WRITE_MODE, "latch", "touch", "write");
        tf.testSettableBooleanValue ("transport.isArrangerAutomationWriteEnabled", transport.isArrangerAutomationWriteEnabled ());
        tf.testBooleanValue ("transport.isAutomationOverrideActive", transport.isAutomationOverrideActive ());
        tf.testSettableBooleanValue ("transport.isArrangerLoopEnabled", transport.isArrangerLoopEnabled ());
        tf.testSettableBooleanValue ("transport.isPunchInEnabled", transport.isPunchInEnabled ());
        tf.testSettableBooleanValue ("transport.isPunchOutEnabled", transport.isPunchOutEnabled ());
        tf.testSettableBooleanValue ("transport.isMetronomeEnabled", transport.isMetronomeEnabled ());
        tf.testSettableBooleanValue ("transport.isMetronomeTickPlaybackEnabled", transport.isMetronomeTickPlaybackEnabled ());

        tf.testSettableRangedValue ("transport.metronomeVolume", transport.metronomeVolume (), Double.valueOf (0.75), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.6), "-12.0 dB");
        tf.testSettableBooleanValue ("transport.isMetronomeAudibleDuringPreRoll", transport.isMetronomeAudibleDuringPreRoll ());
        tf.testEnumValue ("transport.preRoll", transport.preRoll (), PRE_ROLL, "none", "one_bar", "four_bars");

        tf.testParameter ("transport.tempo", transport.tempo (), Double.valueOf (0.1393188854489164), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.1393188854489164), "110.00 BPM", "Tempo");
        // The play position was moved by playing in the isPlaying test, therefore reset it first
        host.scheduleTask (() -> tf.scheduleFunction (() -> transport.getPosition ().set (0.0)), TestFramework.ANSWER_DELAY);
        tf.testSettableBeatTimeValue ("transport.getPosition", transport.getPosition (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (10.0), TAG_TIME_START);
        // API 10
        tf.testDoubleValue ("transport.playPosition", transport.playPosition (), Double.valueOf (0.0), null, null, null);
        tf.testDoubleValue ("transport.playPositionInSeconds", transport.playPositionInSeconds (), Double.valueOf (0.0), null, null, null);
        tf.testSettableBeatTimeValue ("transport.playStartPosition", transport.playStartPosition (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (4.0), Double.valueOf (2.0), TAG_TIME_START);
        tf.testDoubleValue ("transport.playStartPositionInSeconds", transport.playStartPositionInSeconds (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (2.0), Double.valueOf (1.0));
        tf.testSettableBeatTimeValue ("transport.getInPosition", transport.getInPosition (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (10.0), TAG_TIME_START);
        tf.testSettableBeatTimeValue ("transport.getOutPosition", transport.getOutPosition (), Double.valueOf (4.0), Double.valueOf (1.0), Double.valueOf (2.0), Double.valueOf (10.0), "002:01:01:00");

        tf.testSettableBeatTimeValue ("transport.arrangerLoopStart", transport.arrangerLoopStart (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.5), TAG_TIME_START);
        tf.testSettableBeatTimeValue ("transport.arrangerLoopDuration", transport.arrangerLoopDuration (), Double.valueOf (4.0), Double.valueOf (0.25), Double.valueOf (4.0), Double.valueOf (2.0), "001:00:00:00");

        tf.testParameter ("transport.crossfade", transport.crossfade (), Double.valueOf (0.5), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.75), "0.00 %", "Crossfade");

        final TimeSignatureValue timeSignature = transport.timeSignature ();
        tf.testTimeSignature ("transport.getTimeSignature", timeSignature, "4/4", "3/4", "5/8", "15/16");
        tf.testIntegerValue ("transport.timeSignature.numerator", timeSignature.numerator (), Integer.valueOf (4), Integer.valueOf (2), Integer.valueOf (3), Integer.valueOf (5));
        tf.testIntegerValue ("transport.timeSignature.denominator", timeSignature.denominator (), Integer.valueOf (4), Integer.valueOf (8), Integer.valueOf (16), Integer.valueOf (16));
        tf.testIntegerValue ("transport.timeSignature.ticks", timeSignature.ticks (), Integer.valueOf (16), Integer.valueOf (8), Integer.valueOf (32), Integer.valueOf (16));

        tf.testEnumValue ("transport.clipLauncherPostRecordingAction", transport.clipLauncherPostRecordingAction (), LAUNCHER_POST_REC_ACTIONS, "off", "play_recorded", "play_random");
        tf.testSettableBeatTimeValue ("transport.getClipLauncherPostRecordingTimeOffset", transport.getClipLauncherPostRecordingTimeOffset (), Double.valueOf (4.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (10.0), "001:00:00:00");

        // API 8
        tf.testSettableEnumValue ("transport.defaultLaunchQuantization", transport.defaultLaunchQuantization (), LAUNCH_QUANTIZATION_VALUES, LAUNCH_QUANTIZATION_VALUES[4]);

        // API 14
        tf.testSettableBooleanValue ("transport.isFillModeActive", transport.isFillModeActive ());

        // API 26
        tf.testBooleanValue ("transport.isLauncherActive", transport.isLauncherActive (), Boolean.FALSE);
        // The discrete values are normalized to the range of [0..1], e.g. D is 2 / 11
        tf.testParameter ("transport.rootKey", transport.rootKey (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (2.0 / 11.0), "C", "Root Key");
        tf.testParameter ("transport.scale", transport.scale (), Double.valueOf (0.0), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (1.0 / 22.0), "Major", "Scale");
        // API 20 and 23
        testDiscreteValues (tf, "transport.rootKey", transport.rootKey ().value (), ROOT_KEYS);
        testDiscreteValues (tf, "transport.scale", transport.scale ().value (), SCALES);

        return true;
    }


    private static void testDiscreteValues (final TestFramework tf, final String propertyName, final SettableRangedValue value, final String [] names)
    {
        tf.testIntegerValue (propertyName + ".discreteValueCount", value.discreteValueCount (), Integer.valueOf (names.length));
        tf.testStringArrayValue (propertyName + ".discreteValueNames", value.discreteValueNames (), names);
    }
}
