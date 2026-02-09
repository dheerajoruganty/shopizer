package com.salesmanager.shop.store.api.v1.customer;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.salesmanager.core.model.merchant.MerchantStore;
import com.salesmanager.core.model.reference.language.Language;
import com.salesmanager.shop.model.customer.PersistableCustomer;
import com.salesmanager.shop.model.customer.optin.PersistableCustomerOptin;
import com.salesmanager.shop.store.controller.customer.facade.CustomerFacade;

import io.swagger.annotations.Tag;


/**
 * Optin a customer to newsletter
 * @author carlsamson
 *
 */
@RestController
@RequestMapping(value = "/api/v1", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
@OpenAPIDefinition(
		tags = {@Tag(name = "Manage customer subscription to newsletter", description = "Manage customer subscription to newsletter")}
)
@io.swagger.v3.oas.annotations.tags.Tag(name = "Optin Customer to newsletter")
public class CustomerNewsletterApi {

	@Inject
	private CustomerFacade customerFacade;


  /** Create new optin */
  @PostMapping("/newsletter")
  @Operation(
      method = "POST",
      summary = "Creates a newsletter optin",
      description = "")
  @Parameters({
		  @Parameter(name = "store", schema = @Schema(defaultValue = "DEFAULT")),
		  @Parameter(name = "lang", schema = @Schema(defaultValue = "en"))
  })
  public void create(
      @Valid @RequestBody PersistableCustomerOptin optin,
      @Hidden MerchantStore merchantStore,
      @Hidden Language language) {
		customerFacade.optinCustomer(optin, merchantStore);
	}

  @PutMapping("/newsletter/{email}")
  @Operation(
      method = "PUT",
      summary = "Updates a customer",
      description = "Requires administration access")
  public void update(
      @PathVariable String email,
      @Valid @RequestBody PersistableCustomer customer,
      HttpServletRequest request,
      HttpServletResponse response) {
    throw new UnsupportedOperationException();
  }

  @DeleteMapping("/newsletter/{email}")
  @Operation(
      method = "DELETE",
      summary = "Deletes a customer",
      description = "Requires administration access")
  public ResponseEntity<Void> delete(
      @PathVariable String email, HttpServletRequest request, HttpServletResponse response) {
    throw new UnsupportedOperationException();
  }
}
