package de.hybris.training.core.suggestion.dao.impl;

import de.hybris.platform.core.model.product.ProductModel;

import java.util.Date;
import java.util.List;

public interface MaxOrderProductDao {

   List<ProductModel> findMaxOrderedProductForDateRange(Date startDate, Date endDate);
}
