// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import de.mossgrabers.TestFramework;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorDeviceSlot;
import com.bitwig.extension.controller.api.CursorRemoteControlsPage;
import com.bitwig.extension.controller.api.CursorTrack;
import com.bitwig.extension.controller.api.DeviceBank;
import com.bitwig.extension.controller.api.DeviceSlot;
import com.bitwig.extension.controller.api.PinnableCursorDevice;

import java.util.Collections;


/**
 * Module tests for the Cursor Device class.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class CursorDeviceModule extends TestModule
{
    private static final int NUM_SENDS           = 2;
    private static final int NUM_PARAMS          = 2;
    private static final int NUM_DEVICES_IN_BANK = 2;


    /**
     * Constructor.
     */
    public CursorDeviceModule ()
    {
        super ("Cursor Device");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final CursorTrack cursorTrack = host.createCursorTrack (NUM_SENDS, 0);
        tf.assertNotNull ("Cursor Track not created.", cursorTrack);
        final PinnableCursorDevice cursorDevice = cursorTrack.createCursorDevice ();
        tf.assertNotNull ("Cursor Device not created.", cursorDevice);

        // Make sure that the first track and its first device are selected for testing
        host.scheduleTask (() -> tf.scheduleFunction (() -> {
            cursorTrack.selectFirst ();
            cursorDevice.selectFirst ();
        }), TestFramework.ANSWER_DELAY);

        tf.testBooleanValue ("cursorDevice.exists", cursorDevice.exists (), Boolean.TRUE);
        tf.testSettableBooleanValue ("cursorDevice.isEnabled", cursorDevice.isEnabled ());
        tf.testBooleanValue ("cursorDevice.isPlugin", cursorDevice.isPlugin (), Boolean.FALSE);
        tf.testIntegerValue ("cursorDevice.position", cursorDevice.position (), Integer.valueOf (0));
        tf.testStringValue ("cursorDevice.name", cursorDevice.name (), "Polysynth");
        tf.testBooleanValue ("cursorDevice.hasPrevious", cursorDevice.hasPrevious ());
        tf.testBooleanValue ("cursorDevice.hasNext", cursorDevice.hasNext ());
        tf.testSettableBooleanValue ("cursorDevice.isExpanded", cursorDevice.isExpanded ());
        tf.testSettableBooleanValue ("cursorDevice.isRemoteControlsSectionVisible", cursorDevice.isRemoteControlsSectionVisible ());
        tf.testSettableBooleanValue ("cursorDevice.isWindowOpen", cursorDevice.isWindowOpen (), Boolean.FALSE, null, null);
        tf.testBooleanValue ("cursorDevice.isNested", cursorDevice.isNested (), Boolean.FALSE);
        tf.testBooleanValue ("cursorDevice.hasDrumPads", cursorDevice.hasDrumPads (), Boolean.FALSE);
        tf.testBooleanValue ("cursorDevice.hasLayers", cursorDevice.hasLayers (), Boolean.FALSE);
        tf.testBooleanValue ("cursorDevice.hasSlots", cursorDevice.hasSlots (), Boolean.TRUE);
        tf.testSettableBooleanValue ("cursorDevice.isPinned", cursorDevice.isPinned (), Boolean.FALSE, null, null);
        tf.testStringArrayValue ("cursorDevice.slotNames", cursorDevice.slotNames (), new String []
        {
            "FX",
            "Note FX"
        });

        // Device.getCursorSlot () is declared as DeviceSlot but selectSlot () is only available in
        // CursorDeviceSlot, check if a cast is possible (Framework4Bitwig issue #228)
        final DeviceSlot cursorSlot = cursorDevice.getCursorSlot ();
        tf.assertNotNull ("Cursor slot not created.", cursorSlot);
        host.scheduleTask (() -> tf.scheduleFunction (() -> {
            tf.logTestName ("cursorDevice.getCursorSlot instanceof CursorDeviceSlot");
            tf.assertEquals ("cursorDevice.getCursorSlot instanceof CursorDeviceSlot", Boolean.TRUE, Boolean.valueOf (cursorSlot instanceof CursorDeviceSlot));
        }), TestFramework.ANSWER_DELAY);
        tf.testStringValue ("cursorDevice.presetName", cursorDevice.presetName (), "init");
        tf.testStringValue ("cursorDevice.presetCategory", cursorDevice.presetCategory (), "");
        tf.testStringValue ("cursorDevice.presetCreator", cursorDevice.presetCreator (), "");
        tf.testStringValue ("cursorDevice.sampleName", cursorDevice.sampleName (), "");

        // API 12
        tf.testEnumValue ("cursorDevice.deviceType", cursorDevice.deviceType (), Collections.singleton ("instrument"), null, null, null);

        // API 26
        tf.testBooleanValue ("cursorDevice.hasResource", cursorDevice.hasResource (), Boolean.FALSE);

        final CursorRemoteControlsPage remoteControls = cursorDevice.createCursorRemoteControlsPage (NUM_PARAMS);
        tf.assertNotNull ("Remote controls not created.", remoteControls);

        tf.testBooleanValue ("remoteControls.hasPrevious", remoteControls.hasPrevious (), Boolean.TRUE);
        tf.testBooleanValue ("remoteControls.hasNext", remoteControls.hasNext (), Boolean.TRUE);
        tf.testIntegerValue ("remoteControls.selectedPageIndex", remoteControls.selectedPageIndex (), Integer.valueOf (1), Integer.valueOf (0), Integer.valueOf (7), Integer.valueOf (5));
        tf.testIntegerValue ("remoteControls.pageCount", remoteControls.pageCount (), Integer.valueOf (8));
        tf.testStringValue ("remoteControls.getName", remoteControls.getName (), "OSC1");
        tf.testStringArrayValue ("remoteControls.pageNames", remoteControls.pageNames (), new String []
        {
            "Common",
            "OSC1",
            "OSC2",
            "MIX/AMP",
            "FILTER",
            "FILTER/EG",
            "GLOBAL",
            "Envelope"
        });
        tf.testParameter ("remoteControls.getParameter (0)", remoteControls.getParameter (0), Double.valueOf (0.5), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.6), "0.00 st", "Osc1Pitch", "Parameter Name 1", "Parameter Name 2", "Parameter Name 3");
        tf.testParameter ("remoteControls.getParameter (1)", remoteControls.getParameter (1), Double.valueOf (0.5), Double.valueOf (0.0), Double.valueOf (1.0), Double.valueOf (0.6), "0.00 %", "Shape1", "Parameter Name 1", "Parameter Name 2", "Parameter Name 3");

        // API 17 - not set for testing since this would start mapping the remote control
        tf.testBooleanValue ("remoteControls.getParameter (0).isBeingMapped", remoteControls.getParameter (0).isBeingMapped (), Boolean.FALSE);

        final DeviceBank siblings = cursorDevice.createSiblingsDeviceBank (NUM_DEVICES_IN_BANK);
        tf.assertNotNull ("Siblings device bank not created.", siblings);

        tf.testIntegerValue ("siblings.itemCount", siblings.itemCount (), Integer.valueOf (1));

        tf.testStringValue ("siblings.getDevice (0).name", siblings.getDevice (0).name (), "Polysynth");
        tf.testStringValue ("siblings.getDevice (1).name", siblings.getDevice (1).name (), "");

        return true;
    }
}
