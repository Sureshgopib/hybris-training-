package de.hybris.training.core.suggestion.dao.impl;


import de.hybris.platform.core.model.product.ProductModel;
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery;
import de.hybris.platform.servicelayer.search.FlexibleSearchService;
import de.hybris.platform.servicelayer.search.SearchResult;

import java.util.Date;
import java.util.List;

public class DefaultMaxOrderDao implements MaxOrderProductDao {


    private FlexibleSearchService flexibleSearchService;

    public FlexibleSearchService getFlexibleSearchService() {
        return flexibleSearchService;
    }

    public void setFlexibleSearchService(FlexibleSearchService flexibleSearchService) {
        this.flexibleSearchService = flexibleSearchService;
    }

    @Override
    public List<ProductModel> findMaxOrderedProductForDateRange(Date startDate, Date endDate) {

        String query = "SELECT {p.pk}, SUM({oe.quantity}) " +
                        "FROM { " +
                        "   Product AS p " +
                        "   JOIN OrderEntry AS oe ON {oe.product} = {p.pk} " +
                        "   JOIN Order AS o ON {oe.order} = {o.pk} " +
                        "} " +
                        "WHERE {o.creationtime} >= ?startDate " +
                        "AND {o.creationtime} <= ?endDate " +
                        "AND {o.versionID} IS NULL " +
                        "GROUP BY {p.pk} " +
                        "ORDER BY SUM({oe.quantity}) DESC";



        FlexibleSearchQuery fsQuery = new FlexibleSearchQuery(query);
        fsQuery.addQueryParameter("startDate", startDate);
        fsQuery.addQueryParameter("endDate", endDate);
        fsQuery.setCount(3);

        SearchResult<ProductModel> result = flexibleSearchService.search(fsQuery);

        return result.getResult();
    }
}
