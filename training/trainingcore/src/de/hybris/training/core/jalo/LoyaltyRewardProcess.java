/*
 *  
 * Copyright (c) 2026 SAP SE or an SAP affiliate company. All rights reserved.
 */
package de.hybris.training.core.jalo;

import de.hybris.platform.jalo.Item;
import de.hybris.platform.jalo.JaloBusinessException;
import de.hybris.platform.jalo.SessionContext;
import de.hybris.platform.jalo.type.ComposedType;
import org.apache.log4j.Logger;

public class LoyaltyRewardProcess extends GeneratedLoyaltyRewardProcess
{
	@SuppressWarnings("unused")
	private static final Logger LOG = Logger.getLogger( LoyaltyRewardProcess.class.getName() );
	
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
    public Integer getCalculatedRewardPoints(SessionContext ctx) {
        return 0;
    }

    @Override
    public void setCalculatedRewardPoints(SessionContext ctx, Integer value) {

    }
}
