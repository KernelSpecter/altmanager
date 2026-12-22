package com.kernelspecter.altmanager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.io.File;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class SavedKeysTest {
    private static final int NONE = 0;
    private static final int F7 = 65;
    private static final int K = 37;

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private File file;

    @Before
    public void setUp() {
        file = new File(tmp.getRoot(), "keys.json");
    }

    @Test
    public void aKeyNobodySetStaysUnset() {
        SavedKeys keys = new SavedKeys(file);
        assertEquals(NONE, keys.settle("Open", NONE));
        assertEquals(NONE, keys.settle("Open", NONE));
        assertFalse(file.exists());
    }

    @Test
    public void aKeySetInControlsComesBackWhenTheGameForgotIt() {
        SavedKeys keys = new SavedKeys(file);
        keys.settle("Open", NONE);
        assertEquals(F7, keys.settle("Open", F7));
        assertEquals(F7, new SavedKeys(file).settle("Open", NONE));
    }

    @Test
    public void aKeyAlreadySetBeforeThisWasAddedIsKept() {
        assertEquals(F7, new SavedKeys(file).settle("Open", F7));
        assertEquals(F7, new SavedKeys(file).settle("Open", NONE));
    }

    @Test
    public void changingOrClearingTheKeyInControlsIsSavedToo() {
        SavedKeys keys = new SavedKeys(file);
        keys.settle("Open", F7);
        assertEquals(K, keys.settle("Open", K));
        assertEquals(K, new SavedKeys(file).settle("Open", F7));
        assertEquals(NONE, keys.settle("Open", NONE));
        assertEquals(NONE, new SavedKeys(file).settle("Open", F7));
    }

    @Test
    public void eachKeyIsSavedOnItsOwn() {
        SavedKeys keys = new SavedKeys(file);
        keys.settle("Open", F7);
        keys.settle("Rejoin", K);
        SavedKeys later = new SavedKeys(file);
        assertEquals(F7, later.settle("Open", NONE));
        assertEquals(K, later.settle("Rejoin", NONE));
    }
}
