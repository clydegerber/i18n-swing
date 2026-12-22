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

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.List;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.MenuDragMouseEvent;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

/**
 * Keeps a long menu on the screen. Swing's menus do not scroll, so a menu with hundreds
 * of items runs off the bottom of the screen and the rest cannot be reached. When the
 * items do not fit, this shows one screenful of them between two arrow items. The menu
 * scrolls while the mouse rests on an arrow, or with the mouse wheel.
 * <p>
 * Every item stays in the menu; the ones outside the window are only hidden, so a
 * look-and-feel change still reaches them all. Where the menu bar is the platform's
 * own, as on macOS, the platform scrolls the menu, so every item is shown.
 */
final class MenuScroller
{
    private static final int SCROLL_INTERVAL_MILLIS = 50;

    private final JMenu menu;
    private final ArrowItem upItem = new ArrowItem(-1);
    private final ArrowItem downItem = new ArrowItem(1);
    private List<? extends JComponent> items = List.of();
    private int firstIndex;
    private int visibleCount;
    private int itemWidth;

    /**
     * Makes a menu scroll when its items do not fit on the screen.
     *
     * @param menu the menu whose items {@link #setItems} supplies.
     */
    MenuScroller(JMenu menu)
    {
        this.menu = menu;
        JPopupMenu popup = menu.getPopupMenu();
        popup.addPopupMenuListener(new PopupMenuListener()
        {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e)
            {
                layOut();
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e)
            {
                upItem.stop();
                downItem.stop();
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e)
            {
                upItem.stop();
                downItem.stop();
            }
        });
        popup.addMouseWheelListener(this::wheelMoved);
    }

    /**
     * Replaces the menu's contents.
     *
     * @param fixedItems items that always show at the top, such as the current choice.
     * @param scrollingItems the items to scroll through.
     */
    void setItems(List<? extends JComponent> fixedItems, List<? extends JComponent> scrollingItems)
    {
        menu.removeAll();
        for (JComponent item : fixedItems)
        {
            menu.add(item);
        }
        menu.add(upItem);
        for (JComponent item : scrollingItems)
        {
            menu.add(item);
        }
        menu.add(downItem);
        items = scrollingItems;
        firstIndex = 0;
        layOut();
    }

    /**
     * Works out how many items fit on the screen and shows that many.
     */
    private void layOut()
    {
        itemWidth = 0;
        for (JComponent item : items)
        {
            itemWidth = Math.max(itemWidth, item.getPreferredSize().width);
        }
        boolean scrolls = !isNativeMenuBar() && items.size() > fitCount();
        visibleCount = scrolls ? fitCount() : items.size();
        upItem.setVisible(scrolls);
        downItem.setVisible(scrolls);
        showWindow();
    }

    /**
     * The number of scrolling items that fit on the screen below the fixed ones.
     */
    private int fitCount()
    {
        if (GraphicsEnvironment.isHeadless() || items.isEmpty())
        {
            return items.size();
        }
        int screenHeight = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
        int rowHeight = Math.max(1, items.get(0).getPreferredSize().height);
        int usedHeight = 2 * upItem.getPreferredSize().height;
        for (Component c : menu.getMenuComponents())
        {
            if (c != upItem && c != downItem && !items.contains(c))
            {
                usedHeight += c.getPreferredSize().height;
            }
        }
        // Leave a few rows for the menu's border and for where it opens on the screen.
        return Math.max(3, (screenHeight - usedHeight) / rowHeight - 4);
    }

    /**
     * Whether the platform draws the menu bar itself, as on macOS with the screen menu bar.
     */
    private static boolean isNativeMenuBar()
    {
        return Boolean.getBoolean("apple.laf.useScreenMenuBar")
                && "com.apple.laf.AquaLookAndFeel".equals(UIManager.getLookAndFeel().getClass().getName());
    }

    /**
     * Moves the window of shown items by a number of rows.
     */
    private void scrollBy(int rows)
    {
        int last = Math.max(0, items.size() - visibleCount);
        int next = Math.max(0, Math.min(last, firstIndex + rows));
        if (next != firstIndex)
        {
            firstIndex = next;
            showWindow();
        }
    }

    private void wheelMoved(MouseWheelEvent e)
    {
        int rows = e.getUnitsToScroll();
        if (0 == rows)
        {
            rows = (int) Math.signum(e.getPreciseWheelRotation());
        }
        scrollBy(rows);
        e.consume();
    }

    /**
     * Shows the items from firstIndex on and hides the rest.
     */
    private void showWindow()
    {
        for (int i = 0; i < items.size(); i++)
        {
            items.get(i).setVisible(i >= firstIndex && i < firstIndex + visibleCount);
        }
        JPopupMenu popup = menu.getPopupMenu();
        popup.revalidate();
        popup.repaint();
    }

    /**
     * A menu item that scrolls the menu while it is armed, which happens when the mouse
     * rests on it or the keyboard selects it.
     */
    private final class ArrowItem extends JMenuItem
    {
        private final Timer timer;
        private int ticks;

        ArrowItem(int direction)
        {
            setIcon(new ArrowIcon(direction < 0));
            setHorizontalAlignment(SwingConstants.CENTER);
            setVisible(false);
            // Speeds up the longer the arrow stays armed, so the far end of a list of
            // hundreds of items is seconds away rather than a minute.
            timer = new Timer(SCROLL_INTERVAL_MILLIS, e ->
            {
                ticks++;
                int rows = ticks < 20 ? 1 : ticks < 50 ? 3 : 8;
                scrollBy(direction * rows);
            });
            getModel().addChangeListener(e ->
            {
                if (getModel().isArmed())
                {
                    if (!timer.isRunning())
                    {
                        ticks = 0;
                        timer.start();
                    }
                }
                else
                {
                    timer.stop();
                }
            });
        }

        void stop()
        {
            timer.stop();
        }

        /**
         * As wide as the widest item, so the menu keeps its width as it scrolls.
         */
        @Override
        public Dimension getPreferredSize()
        {
            Dimension size = super.getPreferredSize();
            return new Dimension(Math.max(size.width, itemWidth), size.height);
        }

        /**
         * Ignores clicks, which would otherwise choose the arrow and close the menu.
         */
        @Override
        protected void processMouseEvent(MouseEvent e)
        {
            if (MouseEvent.MOUSE_RELEASED == e.getID() || MouseEvent.MOUSE_CLICKED == e.getID())
            {
                e.consume();
                return;
            }
            super.processMouseEvent(e);
        }

        /**
         * Ignores the release that ends a press begun elsewhere in the menu, which Swing
         * delivers this way and which would otherwise also choose the arrow.
         */
        @Override
        public void processMenuDragMouseEvent(MenuDragMouseEvent e)
        {
            if (MouseEvent.MOUSE_RELEASED == e.getID())
            {
                e.consume();
                return;
            }
            super.processMenuDragMouseEvent(e);
        }
    }

    /**
     * A small triangle pointing up or down, drawn in the item's text color.
     */
    private static final class ArrowIcon implements Icon
    {
        private static final int SIZE = 9;
        private final boolean up;

        ArrowIcon(boolean up)
        {
            this.up = up;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y)
        {
            Color color = c.getForeground();
            g.setColor(null == color ? Color.DARK_GRAY : color);
            int half = SIZE / 2;
            int top = y + 2;
            int bottom = y + 2 + half;
            if (up)
            {
                g.fillPolygon(new int[] {x, x + SIZE, x + half}, new int[] {bottom, bottom, top}, 3);
            }
            else
            {
                g.fillPolygon(new int[] {x, x + SIZE, x + half}, new int[] {top, top, bottom}, 3);
            }
        }

        @Override
        public int getIconWidth()
        {
            return SIZE;
        }

        @Override
        public int getIconHeight()
        {
            return SIZE / 2 + 4;
        }
    }
}
