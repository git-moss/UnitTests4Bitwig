// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import de.mossgrabers.TestFramework;

import com.bitwig.extension.controller.api.BrowserFilterBank;
import com.bitwig.extension.controller.api.BrowserFilterColumn;
import com.bitwig.extension.controller.api.BrowserPanel;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorDevice;
import com.bitwig.extension.controller.api.CursorTrack;
import com.bitwig.extension.controller.api.PopupBrowser;


/**
 * Module tests for the Browser class.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class BrowserModule extends TestModule
{
    private static final String    NAME_DEVICE         = "Device";
    private static final String    NAME_BITWIG_PRESETS = "Bitwig Presets";
    private static final int       NUM_SENDS           = 2;
    private static final int       NUM_SECTIONS        = 8;

    private static final String [] BROWSER_COLUMNS     =
    {
        "Devices",
        "Plug-ins",
        NAME_BITWIG_PRESETS,
        "Plug-in Presets",
        "Samples",
        "Multisamples",
        "Music",
        "Impulses",
        "Wavetables",
        "Tuning Files",
        "Sliced Audio"
    };

    private static final String [] FILTER_COLUMNS      =
    {
        "Category",
        "Creator",
        NAME_DEVICE,
        "Device Type",
        "File Type",
        "Location",
        "Collections",
        "Tags"
    };

    private static final String [] WILDCARD_ITEMS      =
    {
        "Any Category",
        "Any Creator",
        "All Devices",
        "Any Device Type",
        "Any File Type",
        "All Locations",
        "",
        "Any Tags"
    };

    private static final String [] FILTER_SECTIONS     =
    {
        "Location",
        "File Kind",
        "Category",
        "Creator",
        NAME_DEVICE,
        "Tags"
    };


    /**
     * Constructor.
     */
    public BrowserModule ()
    {
        super ("Browser");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final CursorTrack cursorTrack = host.createCursorTrack (NUM_SENDS, 0);
        final CursorDevice cursorDevice = cursorTrack.createCursorDevice ();
        tf.assertNotNull ("Cursor Device not created.", cursorDevice);

        // Make sure that the first track and its first device are selected for testing
        host.scheduleTask (() -> tf.scheduleFunction (() -> {
            cursorTrack.selectFirst ();
            cursorDevice.selectFirst ();
        }), TestFramework.ANSWER_DELAY);

        final PopupBrowser browser = host.createPopupBrowser ();
        tf.assertNotNull ("Browser not created.", browser);
        browser.exists ().markInterested ();

        host.scheduleTask (() -> delayedBrowserOpen (tf, cursorDevice), TestFramework.ANSWER_DELAY);
        // The browser remembers the last selected content type, therefore select a defined one
        host.scheduleTask (() -> tf.scheduleFunction (() -> browser.selectedContentTypeIndex ().set (2)), TestFramework.ANSWER_DELAY);

        tf.testBooleanValue ("browser.exists", browser.exists (), Boolean.TRUE);
        tf.testStringValue ("browser.selectedContentTypeName", browser.selectedContentTypeName (), NAME_BITWIG_PRESETS);
        tf.testStringArrayValue ("browser.contentTypeNames", browser.contentTypeNames (), BROWSER_COLUMNS);

        tf.testStringValue ("browser.title", browser.title (), "Select replacement content");
        tf.testBooleanValue ("browser.canAudition", browser.canAudition ());
        tf.testSettableBooleanValue ("browser.shouldAudition", browser.shouldAudition ());

        final BrowserFilterColumn [] filterColumns =
        {
            browser.categoryColumn (),
            browser.creatorColumn (),
            browser.deviceColumn (),
            browser.deviceTypeColumn (),
            browser.fileTypeColumn (),
            browser.locationColumn (),
            browser.smartCollectionColumn (),
            browser.tagColumn ()
        };
        for (int i = 0; i < filterColumns.length; i++)
            testFilterColumn (tf, filterColumns[i], i);

        // API 26 - the browser search requires the Beta API. The sources and the number of results
        // depend on the installed content, therefore they are not tested
        tf.testStringValue ("browser.searchText", browser.searchText (), "", "A", "My Search", "Test");
        tf.testStringValue ("browser.selectedSourceName", browser.selectedSourceName (), "Everything");
        tf.testStringValue ("browser.filterSummary", browser.filterSummary (), NAME_BITWIG_PRESETS);
        tf.testIntegerValue ("browser.sources.selectedIndex", browser.sources ().selectedIndex (), Integer.valueOf (-1));

        // The shown filter sections depend on the source and the content type
        final BrowserFilterBank filterBank = browser.createFilterBank (NUM_SECTIONS);
        tf.assertNotNull ("Filter bank not created.", filterBank);
        tf.testIntegerValue ("browser.filterBank.itemCount", filterBank.itemCount (), Integer.valueOf (FILTER_SECTIONS.length));
        for (int i = 0; i < FILTER_SECTIONS.length; i++)
            tf.testStringValue ("browser.filterBank.getItemAt (" + i + ").name", filterBank.getItemAt (i).name (), FILTER_SECTIONS[i]);

        // The browser panel only exists if it is shown in the main window
        final BrowserPanel browserPanel = host.createBrowserPanel ();
        tf.assertNotNull ("Browser panel not created.", browserPanel);
        tf.testBooleanValue ("browserPanel.exists", browserPanel.exists (), Boolean.TRUE);
        tf.testStringValue ("browserPanel.selectedSourceName", browserPanel.selectedSourceName (), "Everything");
        tf.testStringValue ("browserPanel.searchText", browserPanel.searchText (), "");

        tf.testIntegerValue ("browser.selectedContentTypeIndex", browser.selectedContentTypeIndex (), Integer.valueOf (2), Integer.valueOf (0), Integer.valueOf (10), Integer.valueOf (4));

        host.scheduleTask (() -> delayedBrowserClose (tf, browser), TestFramework.ANSWER_DELAY);

        return true;
    }


    private static void testFilterColumn (final TestFramework tf, final BrowserFilterColumn column, final int index)
    {
        final String name = FILTER_COLUMNS[index];
        final String columnName = "browser.filterColumn[" + name + "]";
        tf.testBooleanValue (columnName + ".exists", column.exists (), Boolean.TRUE);
        tf.testStringValue (columnName + ".name", column.name (), name);
        tf.testStringValue (columnName + ".getWildcardItem.name", column.getWildcardItem ().name (), WILDCARD_ITEMS[index]);
        // The device and collections columns have no selected wildcard item
        tf.testBooleanValue (columnName + ".getWildcardItem.isSelected", column.getWildcardItem ().isSelected (), Boolean.valueOf (!NAME_DEVICE.equals (name) && !"Collections".equals (name)));

        // API 26
        tf.testBooleanValue (columnName + ".isFiltering", column.isFiltering (), Boolean.FALSE);
        tf.testStringValue (columnName + ".filterSummary", column.filterSummary (), name);
    }


    private static void delayedBrowserOpen (final TestFramework tf, final CursorDevice cursorDevice)
    {
        tf.scheduleFunction (new BrowserStarter (cursorDevice));
    }


    private static void delayedBrowserClose (final TestFramework tf, final PopupBrowser browser)
    {
        tf.scheduleFunction (browser::cancel);
    }


    /**
     * Start a browser.
     */
    public static class BrowserStarter implements Runnable
    {
        private final CursorDevice cursorDevice;


        /**
         * Constructor.
         *
         * @param cursorDevice The cursor device
         */
        public BrowserStarter (final CursorDevice cursorDevice)
        {
            this.cursorDevice = cursorDevice;
        }


        /** {@inheritDoc} */
        @Override
        public void run ()
        {
            this.cursorDevice.replaceDeviceInsertionPoint ().browse ();
        }
    }
}
