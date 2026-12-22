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

package dev.javai18n.swing;

import java.awt.Color;
import java.awt.Font;
import java.util.MissingResourceException;
import javax.accessibility.AccessibleContext;
import javax.swing.JColorChooser;
import javax.swing.colorchooser.ColorSelectionModel;
import dev.javai18n.core.Localizable;
import dev.javai18n.core.Localizable.LocaleEventListener;
import dev.javai18n.core.Resource;
import dev.javai18n.core.Resourceful;
import static dev.javai18n.swing.SwingLogger.SWING_LOGGER;

/**
 * A JColorChooser that participates in locale change events, updating its accessible metadata,
 * font, name, and tooltip whenever the application locale changes.
 *
 * <p>The internal panel labels (tab titles such as "Swatches", "HSL", "RGB") are drawn from
 * {@code UIManager} and update with the JVM's default locale independently of this component.
 * The accessible name, accessible description, tooltip, font, and component name controlled here
 * keep the component's programmatic identity consistent with the rest of the locale-aware UI.</p>
 */
public class ResourcefulJColorChooser extends JColorChooser implements Resourceful, LocaleEventListener
{
    private static final long serialVersionUID = 1L;

    static
    {
        SwingModuleRegistrar.ensureRegistered();
    }

    /**
     * Create a ResourcefulJColorChooser with the specified Resource and white as the initial color.
     * @param resource A Resource containing a JComponentPropertyBundle.
     * @return A ResourcefulJColorChooser registered to listen to LocaleEvents from the resource's source.
     */
    public static ResourcefulJColorChooser create(Resource resource)
    {
        ResourcefulJColorChooser chooser = new ResourcefulJColorChooser(resource);
        chooser.initialize();
        return chooser;
    }

    /**
     * Create a ResourcefulJColorChooser with the specified Resource and initial color.
     * @param resource     A Resource containing a JComponentPropertyBundle.
     * @param initialColor The color initially shown in the chooser.
     * @return A ResourcefulJColorChooser registered to listen to LocaleEvents from the resource's source.
     */
    public static ResourcefulJColorChooser create(Resource resource, Color initialColor)
    {
        ResourcefulJColorChooser chooser = new ResourcefulJColorChooser(resource, initialColor);
        chooser.initialize();
        return chooser;
    }

    /**
     * Create a ResourcefulJColorChooser with the specified Resource and color-selection model.
     * @param resource A Resource containing a JComponentPropertyBundle.
     * @param model    The {@link ColorSelectionModel} to use.
     * @return A ResourcefulJColorChooser registered to listen to LocaleEvents from the resource's source.
     */
    public static ResourcefulJColorChooser create(Resource resource, ColorSelectionModel model)
    {
        ResourcefulJColorChooser chooser = new ResourcefulJColorChooser(resource, model);
        chooser.initialize();
        return chooser;
    }

    private final transient SwingResourcefulDelegate delegate;

    /**
     * Constructs a JColorChooser bound to the given resource with white as the initial color.
     * @param resource The resource identifying the locale source and bundle key.
     */
    protected ResourcefulJColorChooser(Resource resource)
    {
        this.delegate = new SwingResourcefulDelegate(resource, this::setLocale,
                this::updateLocaleSpecificValues);
    }

    /**
     * Constructs a JColorChooser bound to the given resource with the specified initial color.
     * @param resource     The resource identifying the locale source and bundle key.
     * @param initialColor The color initially shown in the chooser.
     */
    protected ResourcefulJColorChooser(Resource resource, Color initialColor)
    {
        super(initialColor);
        this.delegate = new SwingResourcefulDelegate(resource, this::setLocale,
                this::updateLocaleSpecificValues);
    }

    /**
     * Constructs a JColorChooser bound to the given resource with the specified color-selection model.
     * @param resource The resource identifying the locale source and bundle key.
     * @param model    The {@link ColorSelectionModel} to use.
     */
    protected ResourcefulJColorChooser(Resource resource, ColorSelectionModel model)
    {
        super(model);
        this.delegate = new SwingResourcefulDelegate(resource, this::setLocale,
                this::updateLocaleSpecificValues);
    }

    /**
     * Registers this component as a locale-event listener on its resource source and
     * applies the initial locale-specific values from the resource bundle.
     */
    protected final void initialize()
    {
        delegate.initialize();
    }

    /**
     * Applies locale-specific values from the associated resource bundle to this component.
     */
    protected void updateLocaleSpecificValues()
    {
        try
        {
            JComponentPropertyBundle props = (JComponentPropertyBundle) getResource().getObject();
            Font font = props.getFont();
            if (null != font) setFont(font);
            String name = props.getName();
            if (null != name) setName(name);
            String toolTipText = props.getToolTipText();
            if (null != toolTipText) setToolTipText(toolTipText);
            AccessibleContext ctx = getAccessibleContext();
            if (null != ctx)
            {
                String accessibleName = props.getAccessibleName();
                if (null != accessibleName) ctx.setAccessibleName(accessibleName);
                String accessibleDescription = props.getAccessibleDescription();
                if (null != accessibleDescription) ctx.setAccessibleDescription(accessibleDescription);
            }
        }
        catch (MissingResourceException ex)
        {
            SWING_LOGGER.log(System.Logger.Level.WARNING, "missing.resource.for.color.chooser", ex);
        }
    }

    @Override
    public void processLocaleEvent(Localizable.LocaleEvent event)
    {
        delegate.processLocaleEvent(event);
    }

    @Override
    public Resource getResource()
    {
        return delegate.getResource();
    }

    @Override
    public void setResource(Resource resource)
    {
        delegate.setResource(resource);
    }

    /**
     * Unregister this component as a locale-event listener on its resource's source.
     * Call this when the component is being permanently discarded so that it does not
     * accumulate in the source's listener list.
     * See the {@linkplain dev.javai18n.swing package documentation} for when this is needed.
     */
    public void dispose()
    {
        delegate.dispose();
    }
}
