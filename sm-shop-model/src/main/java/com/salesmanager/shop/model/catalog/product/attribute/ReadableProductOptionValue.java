package com.salesmanager.shop.model.catalog.product.attribute;

import java.io.Serial;

public class ReadableProductOptionValue extends ProductOptionValue {

	/**
	 * 
	 */
	@Serial
	private static final long serialVersionUID = 1L;
	
	private String price;
	private String image;
	private String name;


	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getImage() {
		return image;
	}

	public void setImage(String image) {
		this.image = image;
	}

}
