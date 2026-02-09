package com.salesmanager.shop.store.api.v1.product;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import java.util.ArrayList;
import java.util.List;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.salesmanager.core.business.services.catalog.category.CategoryService;
import com.salesmanager.core.business.services.catalog.product.ProductService;
import com.salesmanager.core.model.catalog.category.Category;
import com.salesmanager.core.model.catalog.product.Product;
import com.salesmanager.core.model.catalog.product.ProductCriteria;
import com.salesmanager.core.model.merchant.MerchantStore;
import com.salesmanager.core.model.reference.language.Language;
import com.salesmanager.shop.model.catalog.product.LightPersistableProduct;
import com.salesmanager.shop.model.catalog.product.PersistableProduct;
import com.salesmanager.shop.model.catalog.product.ProductPriceRequest;
import com.salesmanager.shop.model.catalog.product.ReadableProduct;
import com.salesmanager.shop.model.catalog.product.ReadableProductList;
import com.salesmanager.shop.model.catalog.product.ReadableProductPrice;
import com.salesmanager.shop.model.catalog.product.product.definition.PersistableProductDefinition;
import com.salesmanager.shop.model.catalog.product.product.definition.ReadableProductDefinition;
import com.salesmanager.shop.model.entity.Entity;
import com.salesmanager.shop.model.entity.EntityExists;
import com.salesmanager.shop.store.api.exception.ResourceNotFoundException;
import com.salesmanager.shop.store.api.exception.UnauthorizedException;
import com.salesmanager.shop.store.controller.product.facade.ProductDefinitionFacade;
import com.salesmanager.shop.store.controller.product.facade.ProductFacade;
import com.salesmanager.shop.utils.ImageFilePath;

import io.swagger.annotations.Tag;

/**
 * API to create, read, update and delete a Product API.
 *
 * @author Carl Samson
 */
@Controller
@RequestMapping("/api")
@OpenAPIDefinition(
		tags = {
				@Tag(name = "Product management resource", description = "View product, Add product, edit product and delete product")}
)
@io.swagger.v3.oas.annotations.tags.Tag(name = "Product display and management resource (Product display and Management Api)")
public class ProductApi {

	@Inject
	private CategoryService categoryService;

	@Inject
	private ProductService productService;

	@Inject
	private ProductFacade productFacade;

	@Autowired
	private ProductDefinitionFacade productDefinitionFacade;

	@Inject
	@Qualifier("img")
	private ImageFilePath imageUtils;

	private static final Logger LOGGER = LoggerFactory.getLogger(ProductApi.class);

	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/v1/private/product", "/auth/products" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody PersistableProduct create(@Valid @RequestBody PersistableProduct product,
			@Hidden MerchantStore merchantStore, @Hidden Language language, HttpServletRequest request,
			HttpServletResponse response) {

		productFacade.saveProduct(merchantStore, product, language);
		return product;

	}

	@ResponseStatus(HttpStatus.OK)
	@PutMapping({ "/v1/private/product/{id}", "/auth/product/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	@Operation(method = "PUT", summary = "Update product", description = "")
	public @ResponseBody PersistableProduct update(@PathVariable Long id,
			@Valid @RequestBody PersistableProduct product, @Hidden MerchantStore merchantStore,
			HttpServletRequest request, HttpServletResponse response) {

		try {
			// Make sure we have consistency in this request
			if (!id.equals(product.getId())) {
				response.sendError(400, "Error url id does not match object id");
				return null;
			}

			PersistableProduct saved = productFacade.saveProduct(merchantStore, product,
					merchantStore.getDefaultLanguage());
			return saved;
		} catch (Exception e) {
			LOGGER.error("Error while updating product", e);
			try {
				response.sendError(503, "Error while updating product " + e.getMessage());
			} catch (Exception ignore) {
			}

			return null;
		}
	}

	/** updates price quantity **/
	@ResponseStatus(HttpStatus.OK)
	@PatchMapping(value = "/v1/private/product/{id}", produces = { APPLICATION_JSON_VALUE })
	@Operation(method = "PATCH", summary = "Update product inventory", description = "Updates product inventory")
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void update(@PathVariable Long id, @Valid @RequestBody LightPersistableProduct product,
			@Hidden MerchantStore merchantStore, @Hidden Language language) {
		productFacade.update(id, product, merchantStore, language);
		return;

	}

	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/v1/private/product/{id}", "/auth/product/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void delete(@PathVariable Long id, @Hidden MerchantStore merchantStore, @Hidden Language language) {

		productFacade.deleteProduct(id, merchantStore);
	}

	/**
	 * Filtering product lists based on product attributes ?category=1
	 * &manufacturer=2 &type=... &lang=en|fr NOT REQUIRED, will use request
	 * language &start=0 NOT REQUIRED, can be used for pagination &count=10 NOT
	 * REQUIRED, can be used to limit item count
	 *
	 * @param request
	 * @param response
	 * @return
	 * @throws Exception
	 */
	@GetMapping("/v1/products")
	@ResponseBody
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public ReadableProductList list(@RequestParam(value = "lang", required = false) String lang,
			@RequestParam(value = "category", required = false) Long category,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "sku", required = false) String sku,
			@RequestParam(value = "manufacturer", required = false) Long manufacturer,
			@RequestParam(value = "optionValues", required = false) List<Long> optionValueIds,
			@RequestParam(value = "status", required = false) String status,
			@RequestParam(value = "owner", required = false) Long owner,
			@RequestParam(value = "page", required = false) Integer page, // current
																			// page
																			// 0
																			// ..
																			// n
																			// allowing
																			// navigation
			@RequestParam(value = "count", required = false) Integer count, // count
																			// per
																			// page
			@Hidden MerchantStore merchantStore, @Hidden Language language, HttpServletRequest request,
			HttpServletResponse response) throws Exception {

		ProductCriteria criteria = new ProductCriteria();

		// do not use legacy pagination anymore
		if (lang != null) {
			criteria.setLanguage(lang);
		} else {
			criteria.setLanguage(language.getCode());
		}
		if (!StringUtils.isBlank(status)) {
			criteria.setStatus(status);
		}
		if (category != null) {
			List<Long> categoryIds = new ArrayList<Long>();
			categoryIds.add(category);
			criteria.setCategoryIds(categoryIds);
		}
		if (manufacturer != null) {
			criteria.setManufacturerId(manufacturer);
		}

		if (CollectionUtils.isNotEmpty(optionValueIds)) {
			criteria.setOptionValueIds(optionValueIds);
		}

		if (owner != null) {
			criteria.setOwnerId(owner);
		}

		if (page != null) {
			criteria.setStartPage(page);
		}

		if (count != null) {
			criteria.setMaxCount(count);
		}

		if (!StringUtils.isBlank(name)) {
			criteria.setProductName(name);
		}

		if (!StringUtils.isBlank(sku)) {
			criteria.setCode(sku);
		}

		// TODO
		// RENTAL add filter by owner
		// REPOSITORY to use the new filters

		try {
			return productFacade.getProductListsByCriterias(merchantStore, language, criteria);

		} catch (Exception e) {

			LOGGER.error("Error while filtering products product", e);
			try {
				response.sendError(503, "Error while filtering products " + e.getMessage());
			} catch (Exception ignore) {
			}

			return null;
		}
	}

	/**
	 * API for getting a product
	 *
	 * @param id
	 * @param lang
	 *            ?lang=fr|en|...
	 * @param response
	 * @return ReadableProduct
	 * @throws Exception
	 *             <p>
	 *             /api/v1/products/123
	 */
	@GetMapping("/v1/products/{id}")
	@Operation(method = "GET", summary = "Get a product by id", description = "For administration and shop purpose. Specifying ?merchant is required otherwise it falls back to DEFAULT")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Single product found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReadableProduct.class))) })
	@ResponseBody
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public ReadableProduct get(@PathVariable final Long id, @RequestParam(value = "lang", required = false) String lang,
			@Hidden MerchantStore merchantStore, @Hidden Language language, HttpServletResponse response)
			throws Exception {
		ReadableProduct product = productFacade.getProduct(merchantStore, id, language);

		if (product == null) {
			response.sendError(404, "Product not fount for id " + id);
			return null;
		}

		return product;
	}

	@PostMapping("/v1/product/{id}/price")
	@Operation(method = "POST", summary = "Calculate product price with variants", description = "Product price calculation from variamts")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Price calculated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReadableProductPrice.class))) })
	@ResponseBody
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public ReadableProductPrice price(@PathVariable final Long id, @RequestBody ProductPriceRequest variants,
			@Hidden MerchantStore merchantStore, @Hidden Language language) {

		return productFacade.getProductPrice(id, variants, merchantStore, language);

	}

	/**
	 * API for getting a product
	 *
	 * @param friendlyUrl
	 * @param lang
	 *            ?lang=fr|en
	 * @param response
	 * @return ReadableProduct
	 * @throws Exception
	 *             <p>
	 *             /api/v1/products/123
	 */
	@GetMapping({ "/v1/products/slug/{friendlyUrl}",
			"/products/friendly/{friendlyUrl}" })
	@Operation(method = "GET", summary = "Get a product by friendlyUrl (slug)", description = "For administration and shop purpose. Specifying ?merchant is "
			+ "required otherwise it falls back to DEFAULT")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Single product found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReadableProduct.class))) })
	@ResponseBody
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public ReadableProduct getByfriendlyUrl(@PathVariable final String friendlyUrl,
			@RequestParam(value = "lang", required = false) String lang, @Hidden MerchantStore merchantStore,
			@Hidden Language language, HttpServletResponse response) throws Exception {
		ReadableProduct product = productFacade.getProductBySeUrl(merchantStore, friendlyUrl, language);

		if (product == null) {
			response.sendError(404, "Product not fount for id " + friendlyUrl);
			return null;
		}

		return product;
	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping(value = { "/v1/private/product/unique" }, produces = MediaType.APPLICATION_JSON_VALUE)
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")) })
	@Operation(method = "GET", summary = "Check if product code already exists", description = "")
	public ResponseEntity<EntityExists> exists(@RequestParam(value = "code") String code,
			@Hidden MerchantStore merchantStore, @Hidden Language language) {

		boolean exists = productFacade.exists(code, merchantStore);
		return new ResponseEntity<EntityExists>(new EntityExists(exists), HttpStatus.OK);

	}

	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping({ "/v1/private/product/{productId}/category/{categoryId}",
			"/v1/auth/product/{productId}/category/{categoryId}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableProduct addProductToCategory(@PathVariable Long productId,
			@PathVariable Long categoryId, @Hidden MerchantStore merchantStore, @Hidden Language language,
			HttpServletResponse response) throws Exception {

		try {
			// get the product
			Product product = productService.getById(productId);

			if (product == null) {
				throw new ResourceNotFoundException("Product id [" + productId + "] is not found");
			}

			if (product.getMerchantStore().getId().intValue() != merchantStore.getId().intValue()) {
				throw new UnauthorizedException(
						"Product id [" + productId + "] does not belong to store [" + merchantStore.getCode() + "]");
			}

			Category category = categoryService.getById(categoryId);

			if (category == null) {
				throw new ResourceNotFoundException("Category id [" + categoryId + "] is not found");
			}

			if (category.getMerchantStore().getId().intValue() != merchantStore.getId().intValue()) {
				throw new UnauthorizedException(
						"Category id [" + categoryId + "] does not belong to store [" + merchantStore.getCode() + "]");
			}

			return productFacade.addProductToCategory(category, product, language);

		} catch (Exception e) {
			LOGGER.error("Error while adding product to category", e);
			try {
				response.sendError(503, "Error while adding product to category " + e.getMessage());
			} catch (Exception ignore) {
			}

			return null;
		}
	}

	@ResponseStatus(HttpStatus.OK)
	@DeleteMapping({ "/v1/private/product/{productId}/category/{categoryId}",
			"/v1/auth/product/{productId}/category/{categoryId}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody ReadableProduct removeProductFromCategory(@PathVariable Long productId,
			@PathVariable Long categoryId, @Hidden MerchantStore merchantStore, @Hidden Language language,
			HttpServletResponse response) {

		try {
			Product product = productService.getById(productId);

			if (product == null) {
				throw new ResourceNotFoundException("Product id [" + productId + "] is not found");
			}

			if (product.getMerchantStore().getId().intValue() != merchantStore.getId().intValue()) {
				throw new UnauthorizedException(
						"Product id [" + productId + "] does not belong to store [" + merchantStore.getCode() + "]");
			}

			Category category = categoryService.getById(categoryId);

			if (category == null) {
				throw new ResourceNotFoundException("Category id [" + categoryId + "] is not found");
			}

			if (category.getMerchantStore().getId().intValue() != merchantStore.getId().intValue()) {
				throw new UnauthorizedException(
						"Category id [" + categoryId + "] does not belong to store [" + merchantStore.getCode() + "]");
			}

			return productFacade.removeProductFromCategory(category, product, language);

		} catch (Exception e) {
			LOGGER.error("Error while removing product from category", e);
			try {
				response.sendError(503, "Error while removing product from category " + e.getMessage());
			} catch (Exception ignore) {
			}

			return null;
		}
	}

	/**
	 * ------------ V2
	 * 
	 * --- product definition
	 */

	@ResponseStatus(HttpStatus.CREATED)
	@PostMapping(value = { "/v2/private/product/definition" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public @ResponseBody Entity createV2(@Valid @RequestBody PersistableProductDefinition product,
			@Hidden MerchantStore merchantStore, @Hidden Language language) {

		// make sure product id is null
		product.setId(null);
		Long id = productDefinitionFacade.saveProductDefinition(merchantStore, product, language);
		Entity returnEntity = new Entity();
		returnEntity.setId(id);
		return returnEntity;

	}

	@ResponseStatus(HttpStatus.OK)
	@PutMapping(value = { "/v2/private/product/definition/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public void updateV2(@PathVariable Long id, @Valid @RequestBody PersistableProductDefinition product,
			@Hidden MerchantStore merchantStore, @Hidden Language language) {

		productDefinitionFacade.update(id, product, merchantStore, language);

	}

	@ResponseStatus(HttpStatus.OK)
	@GetMapping(value = { "/v2/private/product/definition/{id}" })
	@Parameters({ @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
			@Parameter(name = "lang", schema = @Schema(defaultValue = "en")) })
	public ReadableProductDefinition getV2(@PathVariable Long id, @Hidden MerchantStore merchantStore,
			@Hidden Language language) {

		ReadableProductDefinition def = productDefinitionFacade.getProduct(merchantStore, id, language);
		return def;

	}
}
