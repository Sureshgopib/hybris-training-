/*
 *  
 * Copyright (c) 2026 SAP SE or an SAP affiliate company. All rights reserved.
 */
package de.hybris.training.core.jalo;

import de.hybris.platform.jalo.Item;
import de.hybris.platform.jalo.JaloBusinessException;
import de.hybris.platform.jalo.SessionContext;
import de.hybris.platform.jalo.enumeration.EnumerationValue;
import de.hybris.platform.jalo.type.ComposedType;
import org.apache.log4j.Logger;

import java.util.List;

public class TradeInforDevices extends GeneratedTradeInforDevices
{
	@SuppressWarnings("unused")
	private static final Logger LOG = Logger.getLogger( TradeInforDevices.class.getName() );
	
	@Override
	protected Item createItem(final SessionContext ctx, final ComposedType type, final ItemAttributeMap allAttributes) throws JaloBusinessException
	{
		// business code placed here will be executed before the item is created
		// then create the item
		final Item item = super.createItem( ctx, type, allAttributes );
		// business code placed here will be executed after the item was created
		// and return the item
		return item;
	}

    @Override
    public String getBrand(SessionContext ctx) {
        return "";
    }

    @Override
    protected void setBrand(SessionContext ctx, String value) {

    }

    @Override
    public Boolean isGoodCondition(SessionContext ctx) {
        return null;
    }

    @Override
    public void setGoodCondition(SessionContext ctx, Boolean value) {

    }

    @Override
    public List<EnumerationValue> getMentionTheTypesForTradeIn(SessionContext ctx) {
        return List.of();
    }

    @Override
    public void setMentionTheTypesForTradeIn(SessionContext ctx, List<EnumerationValue> value) {

    }

    @Override
    public String getModel(SessionContext ctx) {
        return "";
    }

    @Override
    public void setModel(SessionContext ctx, String value) {

    }
}
