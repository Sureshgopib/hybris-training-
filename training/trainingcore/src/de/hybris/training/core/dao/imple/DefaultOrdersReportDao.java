package de.hybris.training.core.dao.imple;

import de.hybris.platform.core.model.order.OrderModel;
import de.hybris.platform.core.model.product.ProductModel;
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery;
import de.hybris.platform.servicelayer.search.FlexibleSearchService;
import de.hybris.platform.servicelayer.search.SearchResult;
import de.hybris.training.core.dao.OrdersReportDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class DefaultOrdersReportDao implements OrdersReportDao {


    private static final Logger log = LoggerFactory.getLogger(DefaultOrdersReportDao.class);

    @PostConstruct
    public void setUp(){
        log.info(">#DefaultOrdersReportDao created");
    }
    Date currentDate = Date.from(
            LocalDateTime.now()
                    .atZone(ZoneId.systemDefault())
                    .toInstant());
    private FlexibleSearchService flexibleSearchService;
    @Override
    public List<OrderModel> findOrdersModifiedBefore(Date date) {
     final  String query = "SELECT {" + OrderModel.PK + "}FROM {Order AS o} WHERE {o.creationtime} BETWEEN   ?date AND  ?currentDate";

        FlexibleSearchQuery fsq = new FlexibleSearchQuery(query);
        fsq.addQueryParameter("date", date);
        fsq.addQueryParameter("currentDate", currentDate);

        SearchResult<OrderModel> result = getFlexibleSearchService().search(fsq);
        return result.getResult();
    }

    public void setFlexibleSearchService(FlexibleSearchService flexibleSearchService)
    {
        this.flexibleSearchService = flexibleSearchService;
    }

    public FlexibleSearchService getFlexibleSearchService() {
        return flexibleSearchService;
    }
}

