package de.hybris.training.facades.custom.implementation;

import de.hybris.platform.servicelayer.dto.converter.Converter;
import de.hybris.platform.wishlist2.model.Wishlist2Model;
import de.hybris.training.facades.custom.CustomWishListFacade;
import org.training.facades.data.CustomWishListData;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

public class DefaultCustomWishListFacade implements CustomWishListFacade {

    @Resource(name = "customWishListService")
    private de.hybris.training.core.service.CustomWishListService
            customWishListService;

    @Resource(name = "customWishListConverter")
    private Converter<Wishlist2Model, CustomWishListData>
            customWishListConverter;

    // ✅ Get all wishlists
    @Override
    public List<CustomWishListData> getAllWishlists(
            final String customerUid) {
        return customWishListService
                .getAllWishlistsForCustomer(customerUid)
                .stream()
                .map(customWishListConverter::convert)
                .collect(Collectors.toList());
    }

    // ✅ Get single wishlist
    @Override
    public CustomWishListData getWishlistById(
            final Integer wishlistId) {
        return customWishListConverter.convert(
                customWishListService.getWishlistById(wishlistId));
    }

    // ✅ Create wishlist
    @Override
    public CustomWishListData createWishlist(
            final String customerUid,
            final String name,
            final Boolean isPublic) {
        return customWishListConverter.convert(
                customWishListService.createWishlist(
                        customerUid, name, isPublic));
    }

    // ✅ Delete wishlist
    @Override
    public void deleteWishlist(final Integer wishlistId) {
        customWishListService.deleteWishlist(wishlistId);
    }

    // ── Getters & Setters ──────────────────────────────

    public de.hybris.training.core.service.CustomWishListService
    getCustomWishListService() {
        return customWishListService;
    }
    public void setCustomWishListService(
            de.hybris.training.core.service.CustomWishListService
                    customWishListService) {
        this.customWishListService = customWishListService;
    }

    public Converter<Wishlist2Model, CustomWishListData>
    getCustomWishListConverter() {
        return customWishListConverter;
    }
    public void setCustomWishListConverter(
            Converter<Wishlist2Model, CustomWishListData>
                    customWishListConverter) {
        this.customWishListConverter = customWishListConverter;
    }
}