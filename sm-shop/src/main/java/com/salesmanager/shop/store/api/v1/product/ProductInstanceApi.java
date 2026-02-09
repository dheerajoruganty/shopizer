package com.salesmanager.shop.store.api.v1.product;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.salesmanager.core.model.merchant.MerchantStore;
import com.salesmanager.core.model.reference.language.Language;
import com.salesmanager.shop.model.entity.EntityExists;
import com.salesmanager.shop.store.controller.product.facade.ProductInventoryFacade;

import io.swagger.annotations.Tag;


/**
 * Api to manage ProductInstance
 * 
 * Product instance also known as product variant
 * allows to specify product size, sku and options related to this product instance
 * @author carlsamson
 *
 */
@Controller
@RequestMapping("/api/v1")
@OpenAPIDefinition(
		tags = {
				@Tag(name = "Product instances resource", description = "Manage inventory for a given product")
		}
)
@io.swagger.v3.oas.annotations.tags.Tag(name = "Product instances api")
public class ProductInstanceApi {
  
  @Autowired
  private ProductInventoryFacade productInventoryFacade;
  
  private static final Logger LOGGER = LoggerFactory.getLogger(ProductInstanceApi.class);
  
  
	@GetMapping(value = { "/private/product/instance" }, produces = MediaType.APPLICATION_JSON_VALUE)
	@Parameters({
			@Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "GET", summary = "Check if option set code already exists", description = "")
	public ResponseEntity<EntityExists> exists(
			@RequestParam(value = "code") String code,
			@Hidden MerchantStore merchantStore, 
			@Hidden Language language) {

		//boolean isOptionExist = productVariationFacade.exists(code, merchantStore);
		//return new ResponseEntity<EntityExists>(new EntityExists(isOptionExist), HttpStatus.OK);
		return null;
		
	}

}
