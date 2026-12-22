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

/**
 * Localizable Swing windows and Resourceful versions of the standard Swing components, built on
 * {@code dev.javai18n.core}.
 *
 * <h2>Windows and components</h2>
 * <p>{@link dev.javai18n.swing.LocalizableJFrame}, {@link dev.javai18n.swing.LocalizableJDialog} and
 * {@link dev.javai18n.swing.LocalizableJWindow} are {@code Localizable} top-level windows, each with its own
 * locale. Each Resourceful component, such as {@link dev.javai18n.swing.ResourcefulJButton}, is created with
 * a {@code Resource} whose source is usually its window, by a static {@code create(Resource)} method. It reads
 * its text and other properties from a property bundle stored under the resource's key, and reloads them when
 * the source's locale changes. Updates run on the event dispatch thread, whichever thread changes the
 * locale.</p>
 *
 * <h2>Discarding components</h2>
 * <p>A Resourceful component registers itself as a locale-event listener on its resource's source when it is
 * created, and stays registered until its {@code dispose()} method is called. The source holds a strong
 * reference to each listener, so a component that has been removed from its container but not disposed stays
 * in memory, and keeps reloading its content on every locale change, for as long as its source lives.</p>
 * <p>Call {@code dispose()} on a component when you discard it while its source lives on, for example a
 * panel's components when the panel is removed from a long-lived main frame. A component discarded together
 * with its source, such as a component of a dialog that is its source, needs no {@code dispose()} call: both
 * become unreachable together. {@code setResource(Resource)} moves the listener from the old source to the
 * new one.</p>
 * <p>{@code dispose()} is declared on each Resourceful class rather than on the {@code Resourceful} interface.
 * {@link dev.javai18n.swing.ResourcefulJInternalFrame#dispose()} also disposes the frame, as
 * {@link javax.swing.JInternalFrame#dispose()} does.</p>
 */
package dev.javai18n.swing;
