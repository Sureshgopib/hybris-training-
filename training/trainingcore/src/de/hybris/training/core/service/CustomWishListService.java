package de.hybris.training.core.service;
import de.hybris.platform.wishlist2.model.Wishlist2Model;
import java.util.List;

public interface CustomWishListService {

    List<Wishlist2Model> getAllWishlistsForCustomer(String customerUid);
    Wishlist2Model getWishlistById(Integer wishlistId);
    Wishlist2Model createWishlist(String customerUid,
                                  String name,
                                  Boolean isPublic);
    void deleteWishlist(Integer wishlistId);
}
