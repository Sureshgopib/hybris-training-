package de.hybris.training.core.dao;
import de.hybris.platform.wishlist2.model.Wishlist2Model;
import de.hybris.platform.core.model.user.CustomerModel;
import java.util.List;

public interface CustomWishListDao {

    List<Wishlist2Model> findAllWishlistsByCustomer(CustomerModel customer);
    Wishlist2Model findWishlistById(Integer wishlistId);
}
