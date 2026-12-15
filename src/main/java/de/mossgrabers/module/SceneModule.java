// Written by Jürgen Moßgraber - mossgrabers.de
// (c) 2019-2026
// Licensed under LGPLv3 - http://www.gnu.org/licenses/lgpl-3.0.txt

package de.mossgrabers.module;

import de.mossgrabers.TestFramework;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.Scene;
import com.bitwig.extension.controller.api.SceneBank;


/**
 * Module tests for the Scene class.
 *
 * @author J&uuml;rgen Mo&szlig;graber
 */
public class SceneModule extends TestModule
{
    private static final Double       SCENE_COLOR  = Double.valueOf (0.2862745225429535);
    private static final Double       NO_COLOR     = Double.valueOf (0.0);
    private static final SceneVals [] SCENE_VALUES =
    {
        new SceneVals (true, 0, "1st Scene", 1),
        new SceneVals (true, 1, "2nd Scene", 1),
        new SceneVals (false, 2, "", 0)
    };


    /**
     * Constructor.
     */
    public SceneModule ()
    {
        super ("Scene");
    }


    /** {@inheritDoc} */
    @Override
    public boolean registerTests (final TestFramework tf, final ControllerHost host)
    {
        if (!super.registerTests (tf, host))
            return false;

        final int numScenes = 3;
        final SceneBank sceneBank = host.createSceneBank (numScenes);
        tf.assertNotNull ("Scene Bank not created.", sceneBank);

        // The project has 2 scenes, which fit into the bank, therefore it can't be scrolled. The
        // bank does not follow a cursor, therefore the cursor index can't be set
        tf.testIntegerValue ("sceneBank.itemCount", sceneBank.itemCount (), Integer.valueOf (2));
        tf.testIntegerValue ("sceneBank.scrollPosition", sceneBank.scrollPosition (), Integer.valueOf (0));
        tf.testBooleanValue ("sceneBank.canScrollBackwards", sceneBank.canScrollBackwards (), Boolean.FALSE);
        tf.testBooleanValue ("sceneBank.canScrollForwards", sceneBank.canScrollForwards (), Boolean.FALSE);
        tf.testIntegerValue ("sceneBank.cursorIndex", sceneBank.cursorIndex (), Integer.valueOf (-1));

        for (int i = 0; i < numScenes; i++)
        {
            final Scene scene = sceneBank.getScene (i);
            tf.assertNotNull ("Scene " + i + " not created.", scene);

            final String sceneName = "sceneBank.scene[" + i + "]";

            tf.testBooleanValue (sceneName + ".exists", scene.exists (), Boolean.valueOf (SCENE_VALUES[i].exists));
            tf.testIntegerValue (sceneName + ".sceneIndex", scene.sceneIndex (), Integer.valueOf (SCENE_VALUES[i].sceneIndex));
            if (SCENE_VALUES[i].exists)
                tf.testStringValue (sceneName + ".name", scene.name (), SCENE_VALUES[i].name, "A", "My Test Scene", "Test");
            else
                tf.testStringValue (sceneName + ".name", scene.name (), SCENE_VALUES[i].name);
            tf.testIntegerValue (sceneName + ".clipCount", scene.clipCount (), Integer.valueOf (SCENE_VALUES[i].clipCount));

            // Scenes without a color assigned are grey, non-existing ones are black. The color is
            // not set for testing since there is no way to restore the 'no color' state of a scene
            // via the API: setting the grey assigns the closest palette color instead
            final Double color = SCENE_VALUES[i].exists ? SCENE_COLOR : NO_COLOR;
            tf.testColorValue (sceneName + ".color", scene.color (), color, color, color);
        }

        return true;
    }


    private static class SceneVals
    {
        final boolean exists;
        final int     sceneIndex;
        final String  name;
        final int     clipCount;


        SceneVals (final boolean exists, final int sceneIndex, final String name, final int clipCount)
        {
            this.exists = exists;
            this.sceneIndex = sceneIndex;
            this.name = name;
            this.clipCount = clipCount;
        }
    }
}
