package vn.iotstar.entity;

public enum ProductStatus {
	ACTIVE("Đang bán"),
	INACTIVE("Ngưng bán"),
	OUT_OF_STOCK("Hết hàng");

	private final String label;

	ProductStatus(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
