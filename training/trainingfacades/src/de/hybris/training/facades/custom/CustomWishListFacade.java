package de.hybris.training.facades.custom;
import org.training.facades.data.CustomWishListData;
import java.util.List;

public interface CustomWishListFacade {

    List<CustomWishListData> getAllWishlists(String customerUid);

    CustomWishListData getWishlistById(Integer wishlistId);

    CustomWishListData createWishlist(String customerUid, String name, Boolean isPublic);

    void deleteWishlist(Integer wishlistId);
}
