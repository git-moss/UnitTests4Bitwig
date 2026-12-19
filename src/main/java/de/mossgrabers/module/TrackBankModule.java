// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import java.util.Collections;

import com.bitwig.extension.controller.api.ClipLauncherSlot;
import com.bitwig.extension.controller.api.ClipLauncherSlotBank;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.Send;
import com.bitwig.extension.controller.api.SendBank;
import com.bitwig.extension.controller.api.Track;
import com.bitwig.extension.controller.api.TrackBank;

import de.mossgrabers.TestFramework;


/**
 * Module tests for the TrackBank and Clip class.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class TrackBankModule extends TestModule
{
    private static final String    TAG_COLOR    = ".color";
    private static final int       NUM_TRACKS   = 2;
    private static final int       NUM_SENDS    = 2;
    private static final int       NUM_SCENES   = 2;
    private static final String [] CHANNEL_IDS  =
    {
        "c5997968-d2ff-498f-aecd-642ebac57431",
        "d1a896a0-9f05-419a-9f69-5f06cfe4c677"
    };

    // Colors used in the project
    private static final Double [] COLOR_ORANGE =
    {
        Double.valueOf (1.0),
        Double.valueOf (0.34117648005485535),
        Double.valueOf (0.0235294122248888)
    };

    private static final Double [] COLOR_PINK   =
    {
        Double.valueOf (0.8509804606437683),
        Double.valueOf (0.2196078598499298),
        Double.valueOf (0.4392156862745098)
    };

    private static final Double [] COLOR_BLUE   =
    {
        Double.valueOf (0.0),
        Double.valueOf (0.6000000238418579),
        Double.valueOf (0.8509804010391235)
    };

    // Slots without a clip are black
    private static final Double [] NO_COLOR     =
    {
        Double.valueOf (0.0),
        Double.valueOf (0.0),
        Double.valueOf (0.0)
    };


    /**
     * Constructor.
     */
    public TrackBankModule ()
    {
        super ("Track Bank");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final TrackBank trackBank = host.createMainTrackBank (NUM_TRACKS, NUM_SENDS, NUM_SCENES);
        tf.assertNotNull ("Track bank not created.", trackBank);

        tf.testIntegerValue ("trackBank.position", trackBank.scrollPosition (), Integer.valueOf (0), Integer.valueOf (0), Integer.valueOf (1), Integer.valueOf (1));
        tf.testBooleanValue ("trackBank.canScrollBackwards", trackBank.canScrollBackwards (), Boolean.FALSE);
        tf.testBooleanValue ("trackBank.canScrollForwards", trackBank.canScrollForwards (), Boolean.FALSE);
        tf.testIntegerValue ("trackBank.itemCount", trackBank.itemCount (), Integer.valueOf (2));
        tf.testIntegerValue ("trackBank.channelCount", trackBank.channelCount (), Integer.valueOf (2));
        tf.testBooleanValue ("trackBank.canScrollChannelsUp", trackBank.canScrollChannelsUp (), Boolean.FALSE);
        tf.testBooleanValue ("trackBank.canScrollChannelsDown", trackBank.canScrollChannelsDown (), Boolean.FALSE);
        // The track bank does not follow a cursor, therefore the cursor index can't be set
        tf.testIntegerValue ("trackBank.cursorIndex", trackBank.cursorIndex (), Integer.valueOf (-1));

        for (int trackIdx = 0; trackIdx < NUM_TRACKS; trackIdx++)
        {
            final String trackName = "track" + trackIdx;

            final Track track = trackBank.getItemAt (trackIdx);
            tf.assertNotNull (trackName + " not created.", track);

            // Channel interface
            tf.testBooleanValue (trackName + ".exists", track.exists (), Boolean.TRUE);
            tf.testStringValue (trackName + ".name", track.name (), trackIdx == 0 ? "Polysynth" : "Audio 2");
            tf.testSettableBooleanValue (trackName + ".isActivated", track.isActivated (), Boolean.TRUE, null, null);
            tf.testSettableBooleanValue (trackName + ".mute", track.mute (), Boolean.FALSE, null, null);
            tf.testSettableBooleanValue (trackName + ".solo", track.solo (), Boolean.FALSE, null, null);
            tf.testBooleanValue (trackName + ".isMutedBySolo", track.isMutedBySolo (), Boolean.FALSE);
            tf.testSettableColorValue (trackName + TAG_COLOR, track.color (), trackIdx == 0 ? COLOR_ORANGE : COLOR_PINK, trackIdx == 0 ? COLOR_PINK : COLOR_ORANGE);
            tf.testParameter (trackName + ".volume", track.volume (), Double.valueOf (trackIdx == 0 ? 0.7937005259840999 : 0.5407418735600996), Double.valueOf (0), Double.valueOf (1.0), Double.valueOf (0.25), trackIdx == 0 ? "0.0 dB" : "-10.0 dB", "Volume", null, null, null);
            tf.testParameter (trackName + ".pan", track.pan (), Double.valueOf (0.5), Double.valueOf (0), Double.valueOf (1.0), Double.valueOf (0.25), "0.00 %", "Pan", null, null, null);

            // Send bank
            final SendBank sendBank = track.sendBank ();
            final Send send0 = sendBank.getItemAt (0);
            tf.testParameter (trackName + ".send0", send0, Double.valueOf (0), Double.valueOf (0), Double.valueOf (1.0), Double.valueOf (0.25), "-Inf dB", "Delay-2", null, null, null);
            tf.testBooleanValue (trackName + ".send0.isPreFader", send0.isPreFader (), Boolean.FALSE);
            tf.testEnumValue (trackName + ".send0.sendMode", send0.sendMode (), Collections.singleton ("AUTO"), "AUTO", "PRE", "POST");
            tf.testSettableBooleanValue (trackName + ".send0.isEnabled", send0.isEnabled (), Boolean.TRUE, Boolean.FALSE, Boolean.TRUE);
            // The color of the FX track, not set for testing since it would change the FX track
            tf.testColorValue (trackName + ".send0.sendChannelColor", send0.sendChannelColor (), Double.valueOf (0.8509804010391235), Double.valueOf (0.21960784494876862), Double.valueOf (0.4431372582912445));

            // Track interface
            tf.testStringValue (trackName + ".trackType", track.trackType (), trackIdx == 0 ? "Instrument" : "Audio");
            tf.testIntegerValue (trackName + ".position", track.position (), Integer.valueOf (trackIdx));
            tf.testBooleanValue (trackName + ".isGroup", track.isGroup (), Boolean.FALSE);
            tf.testBooleanValue (trackName + ".isGroupExpandedInArranger", track.isGroupExpandedInArranger (), Boolean.FALSE);
            tf.testBooleanValue (trackName + ".isGroupExpandedInMixer", track.isGroupExpandedInMixer (), Boolean.FALSE);
            tf.testSettableBooleanValue (trackName + ".arm", track.arm (), Boolean.valueOf (trackIdx == 0), null, null);
            tf.testBooleanValue (trackName + ".monitor", track.isMonitoring (), Boolean.valueOf (trackIdx == 0));
            tf.testEnumValue (trackName + ".monitorMode", track.monitorMode (), Collections.singleton ("AUTO"), "AUTO", "ON", "AUTO");
            tf.testEnumValue (trackName + ".crossFadeMode", track.crossFadeMode (), Collections.singleton (trackIdx == 0 ? "AB" : "B"), "AB", "A", "B");
            tf.testBooleanValue (trackName + ".canHoldNoteData", track.canHoldNoteData (), Boolean.valueOf (trackIdx == 0));
            tf.testBooleanValue (trackName + ".canHoldAudioData", track.canHoldAudioData (), Boolean.valueOf (trackIdx != 0));
            tf.testBooleanValue (trackName + ".isStopped", track.isStopped (), Boolean.FALSE);
            tf.testBooleanValue (trackName + ".isQueuedForStop", track.isQueuedForStop (), Boolean.FALSE);

            // API 20 - the channel IDs are stored in the project
            tf.testStringValue (trackName + ".channelId", track.channelId (), CHANNEL_IDS[trackIdx]);
            // API 22
            tf.testIntegerValue (trackName + ".channelIndex", track.channelIndex (), Integer.valueOf (trackIdx));
            // API 26
            tf.testBooleanValue (trackName + ".hasDeviceChainChannels", track.hasDeviceChainChannels (), Boolean.FALSE);
            tf.testBooleanValue (trackName + ".isLauncherActive", track.isLauncherActive (), Boolean.FALSE);
            tf.testBooleanValue (trackName + ".isQueuedForReturnToArrangement", track.isQueuedForReturnToArrangement (), Boolean.FALSE);
            tf.testSettableBooleanValue (trackName + ".isDeviceChainExpandedInMixer", track.isDeviceChainExpandedInMixer (), Boolean.FALSE, null, null);

            // Test slot (bank) interface
            final ClipLauncherSlotBank cs = track.clipLauncherSlotBank ();
            tf.assertNotNull ("ClipLauncherSlotBank " + trackIdx + " not created.", cs);
            for (int slotIdx = 0; slotIdx < NUM_SCENES; slotIdx++)
            {
                final ClipLauncherSlot slot = cs.getItemAt (slotIdx);

                final String slotName = trackName + ".slot" + slotIdx;
                tf.testBooleanValue (slotName + ".exists", slot.exists (), Boolean.TRUE);
                tf.testStringValue (slotName + ".name", slot.name (), trackIdx == 0 ? slotIdx == 0 ? "Drummerboy" : "" : slotIdx == 0 ? "" : "Yeah!");
                tf.testBooleanValue (slotName + ".hasContent", slot.hasContent (), Boolean.valueOf (trackIdx == slotIdx));
                tf.testIntegerValue (slotName + ".sceneIndex", slot.sceneIndex (), Integer.valueOf (slotIdx));
                // Only slots with a clip can change their color
                if (trackIdx == slotIdx)
                    tf.testSettableColorValue (slotName + TAG_COLOR, slot.color (), trackIdx == 0 ? COLOR_BLUE : COLOR_PINK, trackIdx == 0 ? COLOR_PINK : COLOR_BLUE);
                else
                    tf.testColorValue (slotName + TAG_COLOR, slot.color (), NO_COLOR[0], NO_COLOR[1], NO_COLOR[2]);

                // States
                tf.testBooleanValue (slotName + ".isPlaying", slot.isPlaying (), Boolean.FALSE);
                tf.testBooleanValue (slotName + ".isPlaybackQueued", slot.isPlaybackQueued (), Boolean.FALSE);
                tf.testBooleanValue (slotName + ".isRecording", slot.isRecording (), Boolean.FALSE);
                tf.testBooleanValue (slotName + ".isRecordingQueued", slot.isRecordingQueued (), Boolean.FALSE);
                tf.testBooleanValue (slotName + ".isSelected", slot.isSelected (), Boolean.valueOf (trackIdx == 0 && slotIdx == 0));
                tf.testBooleanValue (slotName + ".isStopQueued", slot.isStopQueued (), Boolean.FALSE);
            }
        }

        // Test FX
        final TrackBank fxTrackBank = host.createEffectTrackBank (NUM_TRACKS, NUM_SCENES);
        tf.assertNotNull ("FX Track bank not created.", fxTrackBank);

        tf.testIntegerValue ("fxTrackBank.itemCount", fxTrackBank.itemCount (), Integer.valueOf (1));
        tf.testBooleanValue ("fxTrackBank.track0.getIsPreFader", fxTrackBank.getItemAt (0).getIsPreFader (), Boolean.FALSE);

        return true;
    }
}
