package com.salesmanager.shop.admin.model.content;

import java.io.Serial;

public class ProductImages extends ContentFiles {

	/**
	 * 
	 */
	@Serial
	private static final long serialVersionUID = 7732719188032287938L;
	private long productId;

	public long getProductId() {
		return productId;
	}

	public void setProductId(long productId) {
		this.productId = productId;
	}

}
