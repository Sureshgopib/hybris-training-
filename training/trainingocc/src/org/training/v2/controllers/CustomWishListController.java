package org.training.v2.controllers;



import de.hybris.training.facades.custom.CustomWishListFacade;
import org.training.facades.data.CustomWishListData;

import de.hybris.platform.commerceservices.request.mapping.annotation.RequestMappingOverride;
import de.hybris.platform.webservicescommons.mapping.DataMapper;
import de.hybris.platform.webservicescommons.mapping.FieldSetLevelHelper;
import de.hybris.platform.webservicescommons.swagger.ApiBaseSiteIdAndUserIdParam;
import de.hybris.platform.webservicescommons.swagger.ApiFieldsParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;
import org.training.occ.dto.CustomWishListWsDTO;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@Tag(name = "CustomWishLists")
@RequestMapping(value = "/{baseSiteId}/users/{userId}/customwishlists")
public class CustomWishListController {

    private static final Logger LOGGER =
            Logger.getLogger(CustomWishListController.class);

    protected static final String DEFAULT_FIELD_SET =
            FieldSetLevelHelper.DEFAULT_LEVEL;

    @Resource(name = "dataMapper")
    private DataMapper dataMapper;

    @Resource(name = "customWishListFacade")
    private CustomWishListFacade customWishListFacade;

    @PostConstruct
    public void setUp(){
        LOGGER.info(">#CustomWishListController created");
    }


    // ✅ GET — All wishlists
    @RequestMapping(method = RequestMethod.GET)
    @Secured({ "ROLE_CUSTOMERGROUP", "ROLE_TRUSTED_CLIENT" })
    public List<CustomWishListWsDTO> getAllWishLists(
            @PathVariable final String userId,
            @RequestParam(defaultValue = DEFAULT_FIELD_SET)
            final String fields) {

        LOGGER.info("Fetching wishlists for: " + userId);

        final List<CustomWishListData> dataList =
                getCustomWishListFacade().getAllWishlists(userId);

        final List<CustomWishListWsDTO> wsDTOs = new ArrayList<>();
        for (final CustomWishListData data : dataList) {
            wsDTOs.add(getDataMapper()
                    .map(data, CustomWishListWsDTO.class, fields));
        }
        return wsDTOs;
    }

    // ✅ GET — Single wishlist
    @RequestMapping(value = "/{wishlistId}",
            method = RequestMethod.GET)
    @RequestMappingOverride
    @Secured({ "ROLE_CUSTOMERGROUP", "ROLE_TRUSTED_CLIENT" })
    @Operation(
            operationId = "getCustomWishListById",
            summary     = "Get a custom wishlist by ID"
    )
    @ApiBaseSiteIdAndUserIdParam
    public CustomWishListWsDTO getWishListById(
            @PathVariable final String userId,
            @PathVariable final Integer wishlistId,
            @ApiFieldsParam
            @RequestParam(defaultValue = DEFAULT_FIELD_SET)
            final String fields) {

        LOGGER.info("Fetching wishlist: " + wishlistId);

        final CustomWishListData data =
                getCustomWishListFacade().getWishlistById(wishlistId);

        return getDataMapper()
                .map(data, CustomWishListWsDTO.class, fields);
    }

    // ✅ POST — Create
    @RequestMapping(method = RequestMethod.POST)
    @RequestMappingOverride
    @Secured({ "ROLE_CUSTOMERGROUP", "ROLE_TRUSTED_CLIENT" })
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            operationId = "createCustomWishList",
            summary     = "Create a custom wishlist"
    )
    @ApiBaseSiteIdAndUserIdParam
    public CustomWishListWsDTO createWishList(
            @PathVariable final String userId,
            @RequestParam final String name,
            @RequestParam(defaultValue = "false")
            final Boolean isPublic,
            @ApiFieldsParam
            @RequestParam(defaultValue = DEFAULT_FIELD_SET)
            final String fields) {

        LOGGER.info("Creating wishlist for: " + userId);

        final CustomWishListData created =
                getCustomWishListFacade()
                        .createWishlist(userId, name, isPublic);

        return getDataMapper()
                .map(created, CustomWishListWsDTO.class, fields);
    }

    // ✅ DELETE
    @RequestMapping(value = "/{wishlistId}",
            method = RequestMethod.DELETE)
    @RequestMappingOverride
    @Secured({ "ROLE_CUSTOMERGROUP", "ROLE_TRUSTED_CLIENT" })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            operationId = "deleteCustomWishList",
            summary     = "Delete a custom wishlist"
    )
    @ApiBaseSiteIdAndUserIdParam
    public void deleteWishList(
            @PathVariable final String userId,
            @PathVariable final Integer wishlistId) {

        LOGGER.info("Deleting wishlist: " + wishlistId);
        getCustomWishListFacade().deleteWishlist(wishlistId);
    }

    // ── Getters & Setters ──────────────────────────────

    public DataMapper getDataMapper() { return dataMapper; }
    public void setDataMapper(DataMapper dataMapper) {
        this.dataMapper = dataMapper;
    }

    public CustomWishListFacade getCustomWishListFacade() {
        return customWishListFacade;
    }
    public void setCustomWishListFacade(
            CustomWishListFacade customWishListFacade) {
        this.customWishListFacade = customWishListFacade;
    }
}