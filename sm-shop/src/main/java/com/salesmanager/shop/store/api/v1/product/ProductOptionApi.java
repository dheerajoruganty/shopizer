package com.salesmanager.shop.store.api.v1.product;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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
import org.springframework.web.multipart.MultipartFile;

import com.salesmanager.core.model.merchant.MerchantStore;
import com.salesmanager.core.model.reference.language.Language;
import com.salesmanager.shop.model.catalog.product.attribute.PersistableProductAttribute;
import com.salesmanager.shop.model.catalog.product.attribute.api.PersistableProductOptionEntity;
import com.salesmanager.shop.model.catalog.product.attribute.api.PersistableProductOptionValueEntity;
import com.salesmanager.shop.model.catalog.product.attribute.api.ReadableProductAttributeEntity;
import com.salesmanager.shop.model.catalog.product.attribute.api.ReadableProductAttributeList;
import com.salesmanager.shop.model.catalog.product.attribute.api.ReadableProductOptionEntity;
import com.salesmanager.shop.model.catalog.product.attribute.api.ReadableProductOptionList;
import com.salesmanager.shop.model.catalog.product.attribute.api.ReadableProductOptionValueEntity;
import com.salesmanager.shop.model.catalog.product.attribute.api.ReadableProductOptionValueList;
import com.salesmanager.shop.model.entity.EntityExists;
import com.salesmanager.shop.store.controller.product.facade.ProductOptionFacade;

import io.swagger.annotations.Tag;

@Controller
@RequestMapping("/api/v1")
@OpenAPIDefinition(
		tags = {
				@Tag(name = "Product attributes /options / options values management resource", description = "Edit product attributes / options and product option values")}
)
@io.swagger.v3.oas.annotations.tags.Tag(name = "Product attributes /options / options values management resource (Product Option Management Api)")
public class ProductOptionApi {

	@Autowired
	private ProductOptionFacade productOptionFacade;

	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/private/product/option" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableProductOptionEntity createOption(
			@Valid @RequestBody PersistableProductOptionEntity option, @Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		ReadableProductOptionEntity entity = productOptionFacade.saveOption(option, merchantStore, language);
		return entity;

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping(value = { "/private/product/option/unique" }, produces = MediaType.APPLICATION_JSON_VALUE)
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "GET", summary = "Check if option code already exists", description = "")
	public ResponseEntity<EntityExists> optionExists(@RequestParam(value = "code") String code,
			@Hidden MerchantStore merchantStore, @Hidden Language language) {

		boolean isOptionExist = productOptionFacade.optionExists(code, merchantStore);
		return new ResponseEntity<EntityExists>(new EntityExists(isOptionExist), HttpStatus.OK);
	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping(value = { "/private/product/option/value/unique" }, produces = MediaType.APPLICATION_JSON_VALUE)
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "GET", summary = "Check if option value code already exists", description = "")
	public ResponseEntity<EntityExists> optionValueExists(@RequestParam(value = "code") String code,
			@Hidden MerchantStore merchantStore, @Hidden Language language) {
		boolean isOptionExist = productOptionFacade.optionValueExists(code, merchantStore);
		return new ResponseEntity<EntityExists>(new EntityExists(isOptionExist), HttpStatus.OK);
	}

	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/private/product/option/value" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableProductOptionValueEntity createOptionValue(
			@Valid @RequestBody PersistableProductOptionValueEntity optionValue,
			//@RequestParam(name = "file", required = false) MultipartFile file, 
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		ReadableProductOptionValueEntity entity = productOptionFacade.saveOptionValue( optionValue,
				merchantStore, language);
		return entity;

	}
	
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/private/product/option/value/{id}/image" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void addOptionValueImage(
			@PathVariable Long id,
			@RequestParam(name = "file", required = true) MultipartFile file, 
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, 
			HttpServletRequest request, HttpServletResponse response) {

		productOptionFacade.addOptionValueImage(file, id, merchantStore, language);


	}
	
	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/private/product/option/value/{id}/image" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void removeOptionValueImage(
			@PathVariable Long id,
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, 
			HttpServletRequest request, HttpServletResponse response) {

		productOptionFacade.removeOptionValueImage(id, merchantStore, language);

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/option/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@ResponseBody
	public ReadableProductOptionEntity getOption(@PathVariable Long id, @Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		return productOptionFacade.getOption(id, merchantStore, language);

	}
	
	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/option/value/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@ResponseBody
	public ReadableProductOptionValueEntity getOptionValue(@PathVariable Long id, @Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		return productOptionFacade.getOptionValue(id, merchantStore, language);

	}

	@ResponseStatus(HttpStatus.OK)
	@PutMapping({ "/private/product/option/{optionId}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void updateOption(@Valid @RequestBody PersistableProductOptionEntity option, @PathVariable Long optionId,
			@Hidden MerchantStore merchantStore, @Hidden Language language, HttpServletRequest request,
			HttpServletResponse response) {
		option.setId(optionId);
		productOptionFacade.saveOption(option, merchantStore, language);
		return;

	}

	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/private/product/option/{optionId}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void deleteOption(@PathVariable Long optionId, @Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		productOptionFacade.deleteOption(optionId, merchantStore);
		return;

	}

	@ResponseStatus(HttpStatus.OK)
	@PutMapping({ "/private/product/option/value/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void updateOptionValue(
			@PathVariable Long id,
			@Valid @RequestBody PersistableProductOptionValueEntity optionValue,
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		optionValue.setId(id);
		productOptionFacade.saveOptionValue(optionValue, merchantStore, language);
		return;

	}

	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/private/product/option/value/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void deleteOptionValue(
			@PathVariable Long id,
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		productOptionFacade.deleteOptionValue(id, merchantStore);
		return;

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/options" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableProductOptionList options(
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, 
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
			@RequestParam(value = "count", required = false, defaultValue = "10") Integer count) {

		return productOptionFacade.options(merchantStore, language, name, page, count);

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/options/values" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableProductOptionValueList optionsValues(
			@Hidden MerchantStore merchantStore, 
			@Hidden Language language,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
			@RequestParam(value = "count", required = false, defaultValue = "10") Integer count) {

		return productOptionFacade.optionValues(merchantStore, language, name, page, count);

	}
	
	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/{id}/attributes" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "GET", summary = "Get product attributes", description = "")
	public @ResponseBody ReadableProductAttributeList attributes(
			@PathVariable Long id,
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		return productOptionFacade.getAttributesList(id, merchantStore, language);

	}
	
	@ResponseStatus(HttpStatus.OK)
	@GetMapping({ "/private/product/{id}/attribute/{attributeId}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "GET", summary = "Get product attributes", description = "")
	public @ResponseBody ReadableProductAttributeEntity getAttribute(
			@PathVariable Long id,
			@PathVariable Long attributeId,
			@Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		ReadableProductAttributeEntity entity = productOptionFacade.getAttribute(id, attributeId, merchantStore, language);
		return entity;

	}
	
	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/private/product/{id}/attribute" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableProductAttributeEntity createAttribute(
			@PathVariable Long id,
			@Valid @RequestBody PersistableProductAttribute attribute, @Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		ReadableProductAttributeEntity entity = productOptionFacade.saveAttribute(id, attribute, merchantStore, language);
		return entity;

	}
	
	@ResponseStatus(HttpStatus.OK)
	@PutMapping({ "/private/product/{id}/attribute/{attributeId}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void updateAttribute(@PathVariable Long id, @Valid @RequestBody PersistableProductAttribute attribute, @PathVariable Long attributeId,
			@Hidden MerchantStore merchantStore, @Hidden Language language, HttpServletRequest request,
			HttpServletResponse response) {

		attribute.setId(attributeId);
		productOptionFacade.saveAttribute(id, attribute, merchantStore, language);
		return;

	}

	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/private/product/{id}/attribute/{attributeId}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void deleteAttribute(@PathVariable Long id,@PathVariable Long attributeId, @Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletRequest request, HttpServletResponse response) {

		productOptionFacade.deleteAttribute(id, attributeId, merchantStore);
		return;

	}

}