package de.hybris.training.core.service.imple;
import de.hybris.training.core.dao.imple.DefaultCustomWishListDao;

import de.hybris.platform.wishlist2.model.Wishlist2Model;
import de.hybris.platform.core.model.user.CustomerModel;
import de.hybris.platform.servicelayer.model.ModelService;
import de.hybris.platform.servicelayer.user.UserService;
import de.hybris.training.core.service.CustomWishListService;

import javax.annotation.Resource;
import java.util.List;

public class DefaultCustomWishListService  implements CustomWishListService {

    @Resource(name = "customWishListDao")
    private DefaultCustomWishListDao customWishListDao;

    @Resource(name = "modelService")
    private ModelService modelService;

    @Resource(name = "userService")
    private UserService userService;

    @Override
    public List<Wishlist2Model> getAllWishlistsForCustomer(
            final String customerUid) {
        final CustomerModel customer =
                (CustomerModel) userService.getUserForUID(customerUid);
        return customWishListDao.findAllWishlistsByCustomer(customer);
    }

    @Override
    public Wishlist2Model getWishlistById(final Integer wishlistId) {
        return customWishListDao.findWishlistById(wishlistId);
    }

    @Override
    public Wishlist2Model createWishlist(final String customerUid,
                                         final String name,
                                         final Boolean isPublic) {
        final CustomerModel customer =
                (CustomerModel) userService.getUserForUID(customerUid);

        final Wishlist2Model wishlist =
                modelService.create(Wishlist2Model.class);
        wishlist.setName(name);
        wishlist.setUser(customer);
        modelService.save(wishlist);
        return wishlist;
    }

    @Override
    public void deleteWishlist(final Integer wishlistId) {
        final Wishlist2Model wishlist =
                customWishListDao.findWishlistById(wishlistId);
        modelService.remove(wishlist);
    }



    public DefaultCustomWishListDao getCustomWishListDao() {
        return customWishListDao;
    }

    public void setCustomWishListDao(DefaultCustomWishListDao customWishListDao) {
        this.customWishListDao = customWishListDao;
    }

    public ModelService getModelService() {
        return modelService;
    }

    public void setModelService(ModelService modelService) {
        this.modelService = modelService;
    }

    public UserService getUserService() {
        return userService;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }
}
