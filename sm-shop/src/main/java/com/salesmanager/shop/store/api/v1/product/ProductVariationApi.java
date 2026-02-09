package com.salesmanager.shop.store.api.v1.product;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.salesmanager.core.model.merchant.MerchantStore;
import com.salesmanager.core.model.reference.language.Language;
import com.salesmanager.shop.model.catalog.product.variation.PersistableProductVariation;
import com.salesmanager.shop.model.catalog.product.variation.ReadableProductVariation;
import com.salesmanager.shop.model.entity.EntityExists;
import com.salesmanager.shop.model.entity.ReadableEntityList;
import com.salesmanager.shop.store.controller.product.facade.ProductVariationFacade;

import io.swagger.annotations.Tag;

@Controller
@RequestMapping("/api/v1")
@OpenAPIDefinition(
		tags = {
				@Tag(name = "Product variation resource", description = "Manage product variation")
		}
)
@io.swagger.v3.oas.annotations.tags.Tag(name = "Product variation api - options and option value used for creating a product instance")
public class ProductVariationApi {
	
	@Autowired
	private ProductVariationFacade productVariationFacade;
	

	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/private/product/variation" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void create(
			@Valid @RequestBody PersistableProductVariation variation, 
			@Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		productVariationFacade.create(variation, merchantStore, language);

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping(value = { "/private/product/variation/unique" }, produces = MediaType.APPLICATION_JSON_VALUE)
	@Parameters({
			@Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "GET", summary = "Check if option set code already exists", description = "")
	public ResponseEntity<EntityExists> exists(
			@RequestParam(value = "code") String code,
			@Hidden MerchantStore merchantStore, 
			@Hidden Language language) {

		boolean isOptionExist = productVariationFacade.exists(code, merchantStore);
		return new ResponseEntity<EntityExists>(new EntityExists(isOptionExist), HttpStatus.OK);
	}


	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/variation/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@ResponseBody
	public ReadableProductVariation get(
			@PathVariable Long id, 
			@Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		return productVariationFacade.get(id, merchantStore, language);

	}


	@ResponseStatus(HttpStatus.OK)
	@PutMapping({ "/private/product/variation/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void update(
			@Valid @RequestBody PersistableProductVariation variation, 
			@PathVariable Long id,
			@Hidden MerchantStore merchantStore, 
			@Hidden Language language) {
		
		variation.setId(id);
		productVariationFacade.update(id, variation, merchantStore, language);

	}


	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/private/product/variation/{id}" })
	@Parameters({
			@Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void delete(
			@PathVariable Long id,
			@Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		productVariationFacade.delete(id, merchantStore);

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/variation" })
	@Parameters({
			@Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableEntityList<ReadableProductVariation> list(
			@Hidden MerchantStore merchantStore,
			@Hidden Language language,
			@RequestParam(value = "page", required = false, defaultValue="0") Integer page,
		    @RequestParam(value = "count", required = false, defaultValue="10") Integer count) {

		return productVariationFacade.list(merchantStore, language, page, count);

		
	}


}
