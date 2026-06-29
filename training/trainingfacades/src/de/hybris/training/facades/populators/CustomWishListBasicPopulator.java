package de.hybris.training.facades.populators;

import de.hybris.platform.converters.Populator;
import de.hybris.platform.servicelayer.dto.converter.ConversionException;
import de.hybris.training.core.model.CustomWishListModel;
import org.training.facades.data.CustomWishListData;


public class CustomWishListBasicPopulator implements Populator<CustomWishListModel, CustomWishListData> {


    @Override
    public void populate(CustomWishListModel customWishListModel, CustomWishListData customWishListData) throws ConversionException {
        customWishListData.setWishlistId(customWishListModel.getWishlistId());
        customWishListData.setName(customWishListModel.getName());
        customWishListData.setTotalItems(customWishListModel.getTotalItems());
        customWishListData.setDescription(customWishListModel.getDescription());


    }
}
