/*
 * Copyright 2026 Clyde Gerber
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.javai18n.swing.test;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JDesktopPane;
import javax.swing.SwingUtilities;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import dev.javai18n.core.Resource;
import dev.javai18n.swing.ResourcefulJInternalFrame;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for ResourcefulJInternalFrame.
 */
public class TestResourcefulJInternalFrame
{

    /**
     * Verify that initial properties are set from the default locale bundle.
     */
    @Test
    public void testInitialProperties()
    {
        TestComponentSource source = TestComponentSource.create();
        ResourcefulJInternalFrame frame = ResourcefulJInternalFrame.create(
                new Resource(source, "TestInternalFrame"));
        assertEquals("TestInternalFrame name", frame.getName());
        assertEquals("Test Internal Frame", frame.getTitle());
        assertEquals("Test internal frame tooltip", frame.getToolTipText());
    }

    /**
     * Verify that properties update when the locale is changed.
     */
    @Test
    public void testLocaleChange()
    {
        TestComponentSource source = TestComponentSource.create();
        ResourcefulJInternalFrame frame = ResourcefulJInternalFrame.create(
                new Resource(source, "TestInternalFrame"));
        assertEquals("Test Internal Frame", frame.getTitle());
        source.setBundleLocale(Locale.FRANCE);
        assertDoesNotThrow(() -> SwingUtilities.invokeAndWait(() -> {}));
        assertEquals("TestInternalFrame nom", frame.getName());
        assertEquals("Cadre Interne Test", frame.getTitle());
    }

    /**
     * Verify that dispose() both stops locale updates and disposes the internal frame as
     * JInternalFrame.dispose() does: the frame is closed, removed from its desktop and
     * INTERNAL_FRAME_CLOSED is fired.
     */
    @Test
    public void testDispose()
    {
        TestComponentSource source = TestComponentSource.create();
        ResourcefulJInternalFrame frame = ResourcefulJInternalFrame.create(
                new Resource(source, "TestInternalFrame"));
        JDesktopPane desktop = new JDesktopPane();
        AtomicInteger closedEvents = new AtomicInteger();
        assertDoesNotThrow(() -> SwingUtilities.invokeAndWait(() ->
        {
            frame.addInternalFrameListener(new InternalFrameAdapter()
            {
                @Override
                public void internalFrameClosed(InternalFrameEvent e)
                {
                    closedEvents.incrementAndGet();
                }
            });
            desktop.add(frame);
            frame.setVisible(true);
            frame.dispose();
        }));
        assertFrameDisposed(frame, desktop, closedEvents);
        assertNoLongerLocalized(source, frame);
    }

    /**
     * Verify that closing the frame with its default close operation, DISPOSE_ON_CLOSE, disposes it
     * completely and stops locale updates.
     */
    @Test
    public void testDefaultCloseAction()
    {
        TestComponentSource source = TestComponentSource.create();
        ResourcefulJInternalFrame frame = ResourcefulJInternalFrame.create(
                new Resource(source, "TestInternalFrame"));
        JDesktopPane desktop = new JDesktopPane();
        AtomicInteger closedEvents = new AtomicInteger();
        assertDoesNotThrow(() -> SwingUtilities.invokeAndWait(() ->
        {
            frame.addInternalFrameListener(new InternalFrameAdapter()
            {
                @Override
                public void internalFrameClosed(InternalFrameEvent e)
                {
                    closedEvents.incrementAndGet();
                }
            });
            frame.setClosable(true);
            desktop.add(frame);
            frame.setVisible(true);
            frame.doDefaultCloseAction();
        }));
        assertFrameDisposed(frame, desktop, closedEvents);
        assertNoLongerLocalized(source, frame);
    }

    private static void assertFrameDisposed(ResourcefulJInternalFrame frame, JDesktopPane desktop,
                                            AtomicInteger closedEvents)
    {
        assertTrue(frame.isClosed(), "frame is not closed");
        assertNull(frame.getParent(), "frame was not removed from its desktop");
        assertEquals(0, desktop.getAllFrames().length, "desktop still contains the frame");
        assertEquals(1, closedEvents.get(), "INTERNAL_FRAME_CLOSED was not fired exactly once");
    }

    private static void assertNoLongerLocalized(TestComponentSource source, ResourcefulJInternalFrame frame)
    {
        source.setBundleLocale(Locale.FRANCE);
        assertDoesNotThrow(() -> SwingUtilities.invokeAndWait(() -> {}));
        assertEquals("Test Internal Frame", frame.getTitle(), "disposed frame still follows locale changes");
    }
}
