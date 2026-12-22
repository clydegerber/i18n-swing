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

import java.awt.Font;
import java.util.MissingResourceException;
import javax.accessibility.AccessibleContext;
import javax.swing.JSpinner;
import javax.swing.SpinnerModel;
import dev.javai18n.core.Localizable;
import dev.javai18n.core.Localizable.LocaleEventListener;
import dev.javai18n.core.Resource;
import dev.javai18n.core.Resourceful;
import static dev.javai18n.swing.SwingLogger.SWING_LOGGER;

/**
 * A JSpinner that participates in locale change events.
 *
 * <p>On locale change, this component updates its locale, accessible name, accessible description,
 * tooltip, font, and component name from the resource bundle, then calls {@code revalidate()} and
 * {@code repaint()} to trigger re-rendering of the embedded editor field.  Because
 * {@link JSpinner.DateEditor} and {@link JSpinner.NumberEditor} carry locale-specific format
 * patterns baked into their formatters at construction time, callers that need the spinner's
 * display format to switch locale should install a new editor in their own
 * {@link dev.javai18n.core.Localizable.LocaleEventListener} registered on the same source.</p>
 */
public class ResourcefulJSpinner extends JSpinner implements Resourceful, LocaleEventListener
{
    private static final long serialVersionUID = 1L;

    static
    {
        SwingModuleRegistrar.ensureRegistered();
    }

    /**
     * Create a ResourcefulJSpinner with the specified Resource and default spinner model.
     * @param resource A Resource containing a JComponentPropertyBundle.
     * @return A ResourcefulJSpinner registered to listen to LocaleEvents from the resource's source.
     */
    public static ResourcefulJSpinner create(Resource resource)
    {
        ResourcefulJSpinner spinner = new ResourcefulJSpinner(resource);
        spinner.initialize();
        return spinner;
    }

    /**
     * Create a ResourcefulJSpinner with the specified Resource and SpinnerModel.
     * @param resource A Resource containing a JComponentPropertyBundle.
     * @param model    The SpinnerModel to use.
     * @return A ResourcefulJSpinner registered to listen to LocaleEvents from the resource's source.
     */
    public static ResourcefulJSpinner create(Resource resource, SpinnerModel model)
    {
        ResourcefulJSpinner spinner = new ResourcefulJSpinner(resource, model);
        spinner.initialize();
        return spinner;
    }

    private final transient SwingResourcefulDelegate delegate;

    /**
     * Constructs a JSpinner bound to the given resource with a default spinner model.
     * @param resource The resource identifying the locale source and bundle key.
     */
    protected ResourcefulJSpinner(Resource resource)
    {
        this.delegate = new SwingResourcefulDelegate(resource, this::setLocale,
                this::updateLocaleSpecificValues);
    }

    /**
     * Constructs a JSpinner bound to the given resource and spinner model.
     * @param resource The resource identifying the locale source and bundle key.
     * @param model    The SpinnerModel to use.
     */
    protected ResourcefulJSpinner(Resource resource, SpinnerModel model)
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
            SWING_LOGGER.log(System.Logger.Level.WARNING, "missing.resource.for.spinner", ex);
        }
        revalidate();
        repaint();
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
