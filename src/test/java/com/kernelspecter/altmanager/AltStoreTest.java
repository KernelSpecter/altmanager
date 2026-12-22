package com.kernelspecter.altmanager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AltStoreTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void addKeepsOrderAndRefusesBadOrDuplicateNames() {
        AltStore s = new AltStore(new File(tmp.getRoot(), "altmanager.json"));
        assertEquals(AltStore.Result.ADDED, s.add("First"));
        assertEquals(AltStore.Result.ADDED, s.add("Second_2"));
        assertEquals(AltStore.Result.DUPLICATE, s.add("first"));
        assertEquals(AltStore.Result.INVALID, s.add("no spaces"));
        assertEquals(Arrays.asList("First", "Second_2"), s.alts());
    }

    @Test
    public void savesAndLoadsBack() throws Exception {
        File f = new File(tmp.getRoot(), "altmanager.json");
        AltStore s = new AltStore(f);
        s.add("One");
        s.add("Two");
        s.remove("One");
        AltStore back = new AltStore(f);
        back.load();
        assertEquals(Collections.singletonList("Two"), back.alts());
    }

    @Test
    public void missingFileIsAnEmptyList() {
        AltStore s = new AltStore(new File(tmp.getRoot(), "none.json"));
        s.load();
        assertTrue(s.alts().isEmpty());
    }

    @Test
    public void corruptFileIsKeptAsideAndTheListStartsEmpty() throws Exception {
        File f = new File(tmp.getRoot(), "altmanager.json");
        FileOutputStream out = new FileOutputStream(f);
        out.write("{ not json".getBytes(StandardCharsets.UTF_8));
        out.close();
        AltStore s = new AltStore(f);
        s.load();
        assertTrue(s.alts().isEmpty());
        assertTrue(new File(tmp.getRoot(), "altmanager.json.bad").isFile());
        assertFalse(f.exists());
    }

    @Test
    public void badNamesInTheFileAreDropped() throws Exception {
        File f = new File(tmp.getRoot(), "altmanager.json");
        FileOutputStream out = new FileOutputStream(f);
        out.write("{\"alts\":[\"Good\",\"bad name\",null,\"good\"]}".getBytes(StandardCharsets.UTF_8));
        out.close();
        AltStore s = new AltStore(f);
        s.load();
        assertEquals(Collections.singletonList("Good"), s.alts());
    }

    @Test
    public void twoGamesSharingTheFileKeepEachOthersAlts() {
        File f = new File(tmp.getRoot(), "altmanager.json");
        AltStore a = new AltStore(f);
        AltStore b = new AltStore(f);
        a.load();
        b.load();
        a.add("One");
        b.add("Two");
        AltStore back = new AltStore(f);
        back.load();
        assertEquals(Arrays.asList("One", "Two"), back.alts());
    }

    @Test
    public void anAltThatCannotBeSavedIsNotReportedAsAdded() throws Exception {
        File notAFolder = tmp.newFile("blocker");
        AltStore s = new AltStore(new File(notAFolder, "altmanager.json"));
        s.load();
        AltStore.Result r = s.add("Lost");
        assertNotEquals(AltStore.Result.ADDED, r);
        assertTrue(s.alts().isEmpty());
    }

    /** Windows only: elsewhere a lock doesn't stop other readers. */
    @Test
    public void aFileThatWasBusyAtStartupIsNotOverwritten() throws Exception {
        Assume.assumeTrue(System.getProperty("os.name").startsWith("Windows"));
        File f = new File(tmp.getRoot(), "altmanager.json");
        AltStore first = new AltStore(f);
        first.add("Old");
        AltStore s = new AltStore(f);
        RandomAccessFile busy = new RandomAccessFile(f, "rw");
        try {
            busy.getChannel().lock();
            s.load();
        } finally {
            busy.close();
        }
        s.add("New");
        AltStore back = new AltStore(f);
        back.load();
        assertEquals(Arrays.asList("Old", "New"), back.alts());
    }

    @Test
    public void anAltThatCannotBeRemovedFromTheFileStaysInTheList() throws Exception {
        File folder = tmp.newFolder("config");
        File f = new File(folder, "altmanager.json");
        AltStore s = new AltStore(f);
        s.add("Stays");
        assertTrue(f.delete() && folder.delete() && folder.createNewFile());
        assertFalse(s.remove("Stays"));
        assertEquals(Collections.singletonList("Stays"), s.alts());
    }

    @Test
    public void askingForAnAltThatIsNotThereGivesNull() {
        AltStore s = new AltStore(new File(tmp.getRoot(), "altmanager.json"));
        s.add("Only");
        assertEquals("Only", s.at(0));
        assertNull(s.at(-1));
        assertNull(s.at(1));
    }
}
