package de.hybris.training.core.dao.imple;

import de.hybris.platform.core.model.order.CartModel;
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery;
import de.hybris.platform.servicelayer.search.FlexibleSearchService;
import de.hybris.platform.servicelayer.search.SearchResult;
import de.hybris.training.core.dao.AbandonedCartDao;
import org.apache.log4j.Logger;

import java.util.*;

public class DefaultAbandonedCartDao    implements AbandonedCartDao {

    private static final Logger LOG = Logger.getLogger(DefaultAbandonedCartDao.class);
    private FlexibleSearchService flexibleSearchService;

    public FlexibleSearchService getFlexibleSearchService() {
        return flexibleSearchService;
    }

    public void setFlexibleSearchService(FlexibleSearchService flexibleSearchService) {
        this.flexibleSearchService = flexibleSearchService;
    }

    private static final String ABANDONED_CART_QUERY =
            "SELECT {c.pk} " +
                    "FROM {Cart AS c " +
                    "  JOIN User AS u ON {c.user} = {u.pk} " +
                    "  LEFT JOIN AbstractOrderEntry AS ae ON {ae.order} = {c.pk} } " +
                    "WHERE {c.modifiedtime} < ?cutoffDate " +
                    "AND {u.uid} NOT LIKE 'anonymous%' " +
                    "GROUP BY {c.pk}, {c.modifiedtime} " +
                    "HAVING COUNT({ae.pk}) > 0 " +
                    "ORDER BY {c.modifiedtime} ASC";




    // PUBLIC METHOD

    @Override
    public List<CartModel> findAbandonedCarts(final int abandonedDays)
    {
        LOG.info("[AbandonedCartDao] Querying carts abandoned for " + abandonedDays + " days");

        // Calculate the cutoff date
        final Date cutoffDate = calculateCutoffDate(abandonedDays);
        LOG.info("[AbandonedCartDao] Cutoff date: " + cutoffDate);

        // Build the typed query with named parameters
        final Map<String, Object> params = new HashMap<>();
        params.put("cutoffDate", cutoffDate);

        final FlexibleSearchQuery query = new FlexibleSearchQuery(ABANDONED_CART_QUERY, params);

        // Set the result type — CartModel (type-safe)
        query.setResultClassList(Collections.singletonList(CartModel.class));

        // Execute the query
        final SearchResult<CartModel> result = getFlexibleSearchService().search(query);

        LOG.info("[AbandonedCartDao] Found " + result.getCount() + " abandoned carts");

        return result.getResult();
    }


    /**
     * Calculates the cutoff date.
     * Any cart last modified BEFORE this date is considered abandoned.
     *
     * Example: abandonedDays=7
     *   Today = 2026-04-28
     *   Cutoff = 2026-04-21
     *   Carts modified before 2026-04-21 = abandoned
     */
    private Date calculateCutoffDate(final int abandonedDays) {
        final Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -abandonedDays);
        // Set to beginning of the day for accurate comparison
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}

