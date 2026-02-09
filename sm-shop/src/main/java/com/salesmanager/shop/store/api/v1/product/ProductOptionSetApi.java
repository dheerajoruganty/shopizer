package com.salesmanager.shop.store.api.v1.product;

import java.util.List;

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
import com.salesmanager.shop.model.catalog.product.attribute.optionset.PersistableProductOptionSet;
import com.salesmanager.shop.model.catalog.product.attribute.optionset.ReadableProductOptionSet;
import com.salesmanager.shop.model.entity.EntityExists;
import com.salesmanager.shop.store.controller.product.facade.ProductOptionSetFacade;

import io.swagger.annotations.Tag;

@Controller
@RequestMapping("/api/v1")
@OpenAPIDefinition(
		tags = {
				@Tag(name = "Product options set /options / options values regroupment management resource", description = "Edit product option set")}
)
@io.swagger.v3.oas.annotations.tags.Tag(name = "Product options set /options / options values regroupment management resource (Product Options Set Management Api)")
public class ProductOptionSetApi {

	@Autowired
	private ProductOptionSetFacade productOptionSetFacade;

	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/private/product/option/set" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void create(
			@Valid @RequestBody PersistableProductOptionSet optionSet, 
			@Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		productOptionSetFacade.create(optionSet, merchantStore, language);

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping(value = { "/private/product/option/set/unique" }, produces = MediaType.APPLICATION_JSON_VALUE)
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "GET", summary = "Check if option set code already exists", description = "")
	public ResponseEntity<EntityExists> exists(
			@RequestParam(value = "code") String code,
			@Hidden MerchantStore merchantStore, 
			@Hidden Language language) {

		boolean isOptionExist = productOptionSetFacade.exists(code, merchantStore);
		return new ResponseEntity<EntityExists>(new EntityExists(isOptionExist), HttpStatus.OK);
	}


	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/option/set/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@ResponseBody
	public ReadableProductOptionSet get(
			@PathVariable Long id, 
			@Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		return productOptionSetFacade.get(id, merchantStore, language);

	}


	@ResponseStatus(HttpStatus.OK)
	@PutMapping({ "/private/product/option/set/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void update(
			@Valid @RequestBody PersistableProductOptionSet option, 
			@PathVariable Long id,
			@Hidden MerchantStore merchantStore, 
			@Hidden Language language) {
		
		option.setId(id);
		productOptionSetFacade.update(id, option, merchantStore, language);

	}


	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/private/product/option/set/{id}" })
	@Parameters({
			@Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void delete(
			@PathVariable Long id,
			@Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		productOptionSetFacade.delete(id, merchantStore);

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/option/set" })
	@Parameters({
			@Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody List<ReadableProductOptionSet> list(
			@Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		return productOptionSetFacade.list(merchantStore, language);
		
	}

}