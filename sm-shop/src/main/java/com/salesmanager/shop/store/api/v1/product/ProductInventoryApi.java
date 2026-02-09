package com.salesmanager.shop.store.api.v1.product;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
import com.salesmanager.shop.model.catalog.product.inventory.PersistableInventory;
import com.salesmanager.shop.model.catalog.product.inventory.ReadableInventory;
import com.salesmanager.shop.model.entity.ReadableEntityList;
import com.salesmanager.shop.store.controller.product.facade.ProductInventoryFacade;

import io.swagger.annotations.Tag;

@Controller
@RequestMapping("/api/v1")
@OpenAPIDefinition(
		tags = {
				@Tag(name = "Product inventory resource", description = "Manage inventory for a given product")
		}
)
@io.swagger.v3.oas.annotations.tags.Tag(name = "Product inventory resource (Product Inventory Api)")
public class ProductInventoryApi {
  
  @Autowired
  private ProductInventoryFacade productInventoryFacade;
  
  private static final Logger LOGGER = LoggerFactory.getLogger(ProductInventoryApi.class);

  @ResponseStatus(HttpStatus.CREATED)
  @PostMapping({"/private/product/inventory"})
  @Parameters({
		  @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
		  @Parameter(name = "lang", schema = @Schema(defaultValue = "en"))
  })
  public @ResponseBody ReadableInventory create(
      @Valid @RequestBody PersistableInventory inventory,
            @Hidden MerchantStore merchantStore,
            @Hidden Language language) {
    return productInventoryFacade.add(inventory.getProductId(), inventory, merchantStore, language);
  }
  
  @ResponseStatus(HttpStatus.OK)
  @PutMapping({"/private/product/{productId}/inventory/{id}"})
  @Parameters({
		  @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
		  @Parameter(name = "lang", schema = @Schema(defaultValue = "en"))
  })
  public void update(
      @PathVariable Long productId,
      @PathVariable Long id,
      @Valid @RequestBody PersistableInventory inventory,
            @Hidden MerchantStore merchantStore,
            @Hidden Language language,
      HttpServletRequest request,
      HttpServletResponse response) {
      inventory.setId(id);
      inventory.setProductId(productId);
      productInventoryFacade.update(productId, inventory, merchantStore, language);

  }
  
  @ResponseStatus(HttpStatus.OK)
  @DeleteMapping({"/private/product/inventory/{id}"})
  @Parameters({
		  @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
		  @Parameter(name = "lang", schema = @Schema(defaultValue = "en"))
  })
  public void delete(
            @PathVariable Long id,
            @Hidden MerchantStore merchantStore,
            @Hidden Language language,
      HttpServletRequest request,
      HttpServletResponse response) {

    productInventoryFacade.delete(id, merchantStore);


  }
  
  @ResponseStatus(HttpStatus.OK)
  @GetMapping({"/private/product/{id}/inventory"})
  @Parameters({
		  @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
		  @Parameter(name = "lang", schema = @Schema(defaultValue = "en"))
  })
  public @ResponseBody
  ReadableEntityList<ReadableInventory> get(
            @PathVariable Long id,
            @Hidden MerchantStore merchantStore,
            @Hidden Language language,
            @RequestParam(value = "child", required = false) String child,
            @RequestParam(value = "page", required = false, defaultValue="0") Integer page,
            @RequestParam(value = "count", required = false, defaultValue="10") Integer count) {
    
    
      return productInventoryFacade.getInventory(id, merchantStore, child, language, page, count);

  }
  
  @ResponseStatus(HttpStatus.OK)
  @GetMapping({"/private/product/{id}/inventory/{inventoryId}"})
  @Parameters({
		  @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
		  @Parameter(name = "lang", schema = @Schema(defaultValue = "en"))
  })
  public @ResponseBody ReadableInventory get(
            @PathVariable Long id,
            @PathVariable Long inventoryId,
            @Hidden MerchantStore merchantStore,
            @Hidden Language language,
      HttpServletRequest request,
      HttpServletResponse response) {
    
    
      return productInventoryFacade.get(id, inventoryId, merchantStore, language);

  }
  
  @ResponseStatus(HttpStatus.OK)
  @GetMapping({"/private/product/{id}/inventory/store/{code}"})
  @Parameters({
		  @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
		  @Parameter(name = "lang", schema = @Schema(defaultValue = "en"))
  })
  public @ResponseBody ReadableInventory get(
            @PathVariable Long id,
            @PathVariable String code,
            @Hidden MerchantStore merchantStore,
            @Hidden Language language,
      HttpServletRequest request,
      HttpServletResponse response) {
    
    
      return productInventoryFacade.get(id, code, language);

  }


}
