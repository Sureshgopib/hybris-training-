package de.hybris.training.core.dao.imple;

import de.hybris.training.core.dao.CustomWishListDao;
import de.hybris.platform.wishlist2.model.Wishlist2Model;
import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.servicelayer.search.FlexibleSearchQuery;
import de.hybris.platform.servicelayer.search.FlexibleSearchService;

import javax.annotation.Resource;
import java.util.List;

public class DefaultCustomWishListDao implements CustomWishListDao {

    @Resource(name = "flexibleSearchService")
    private FlexibleSearchService flexibleSearchService;

    @Override
    public List<Wishlist2Model> findAllWishlistsByCustomer(
            final CustomerModel customer) {

        final String query =
                "SELECT {pk} FROM {Wishlist2} " +
                        "WHERE {user} = ?customer";

        final FlexibleSearchQuery fsQuery = new FlexibleSearchQuery(query);
        fsQuery.addQueryParameter("customer", customer);

        return flexibleSearchService.<Wishlist2Model>search(fsQuery).getResult();
    }

    @Override
    public Wishlist2Model findWishlistById(final Integer wishlistId) {

        final String query =
                "SELECT {pk} FROM {Wishlist2} " +
                        "WHERE {wishlistId} = ?wishlistId";

        final FlexibleSearchQuery fsQuery =
                new FlexibleSearchQuery(query);
        fsQuery.addQueryParameter("wishlistId", wishlistId);

        return flexibleSearchService.searchUnique(fsQuery);
    }

    public FlexibleSearchService getFlexibleSearchService() {
        return flexibleSearchService;
    }

    public void setFlexibleSearchService(
            FlexibleSearchService flexibleSearchService) {
        this.flexibleSearchService = flexibleSearchService;
    }
}

