// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import com.bitwig.extension.controller.api.Arranger;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CueMarker;
import com.bitwig.extension.controller.api.CueMarkerBank;

import de.mossgrabers.TestFramework;


/**
 * Module tests for the Arranger class.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class ArrangerModule extends TestModule
{
    private static final Double MARKER_COLOR = Double.valueOf (0.8980392813682556);


    /**
     * Constructor.
     */
    public ArrangerModule ()
    {
        super ("Arranger");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final Arranger arranger = host.createArranger ();
        tf.assertNotNull ("Arranger not created.", arranger);

        tf.testSettableBooleanValue ("arranger.areCueMarkersVisible", arranger.areCueMarkersVisible ());
        tf.testSettableBooleanValue ("arranger.isPlaybackFollowEnabled", arranger.isPlaybackFollowEnabled ());
        tf.testSettableBooleanValue ("arranger.hasDoubleRowTrackHeight", arranger.hasDoubleRowTrackHeight ());
        tf.testSettableBooleanValue ("arranger.isClipLauncherVisible", arranger.isClipLauncherVisible ());
        tf.testSettableBooleanValue ("arranger.isTimelineVisible", arranger.isTimelineVisible ());
        tf.testSettableBooleanValue ("arranger.isIoSectionVisible", arranger.isIoSectionVisible ());
        tf.testSettableBooleanValue ("arranger.areEffectTracksVisible", arranger.areEffectTracksVisible ());

        // Test markers
        final CueMarkerBank markerBank = arranger.createCueMarkerBank (2);
        tf.assertNotNull ("Marker Bank not created.", markerBank);

        final CueMarker firstMarker = markerBank.getItemAt (0);
        final CueMarker secondMarker = markerBank.getItemAt (1);

        tf.testBooleanValue ("arranger.markers[0].exists", firstMarker.exists (), Boolean.TRUE);
        tf.testStringValue ("arranger.markers[0].name", firstMarker.name (), "My Mark", "A", "My Test Marker", "Test");
        tf.testColorValue ("arranger.markers[0].color", firstMarker.getColor (), MARKER_COLOR, MARKER_COLOR, Double.valueOf (0));

        tf.testBooleanValue ("arranger.markers[1].exists", secondMarker.exists (), Boolean.FALSE);
        tf.testStringValue ("arranger.markers[1].name", secondMarker.name (), "");
        tf.testColorValue ("arranger.markers[1].color", secondMarker.getColor (), Double.valueOf (0), Double.valueOf (0), Double.valueOf (0));

        // API 10
        tf.testSettableBeatTimeValue ("arranger.markers[0].position", firstMarker.position (), Double.valueOf (1.0044946670532227), Double.valueOf (0.0), Double.valueOf (4.0), Double.valueOf (2.0), "001:02:01:01");
        tf.testSettableBeatTimeValue ("arranger.markers[1].position", secondMarker.position (), Double.valueOf (0.0), null, null, null, "001:01:01:00");

        tf.testIntegerValue ("arranger.markerBank.itemCount", markerBank.itemCount (), Integer.valueOf (1));
        // The marker bank does not follow a cursor, therefore the cursor index can't be set
        tf.testIntegerValue ("arranger.markerBank.cursorIndex", markerBank.cursorIndex (), Integer.valueOf (-1));

        return true;
    }
}
