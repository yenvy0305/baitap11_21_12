package vn.iotstar.service;

import java.text.NumberFormat;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.entity.Product;
import vn.iotstar.entity.ProductStatus;
import vn.iotstar.repository.ProductRepository;

@Service
public class VirtualAssistantService {
	private final ProductRepository productRepository;

	public VirtualAssistantService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Transactional(readOnly = true)
	public String answer(String rawQuestion) {
		NumberFormat currency = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
		String question = rawQuestion == null ? "" : rawQuestion.trim().toLowerCase(Locale.ROOT);
		if (question.isBlank()) return "Bạn hãy nhập câu hỏi để mình hỗ trợ nhé.";

		Product mentioned = productRepository.findAll().stream()
				.filter(product -> product.getStatus() == ProductStatus.ACTIVE)
				.filter(product -> question.contains(product.getName().toLowerCase(Locale.ROOT)))
				.findFirst().orElse(null);
		if (mentioned != null) {
			String stock = mentioned.getStockQuantity() > 0
					? "Còn " + mentioned.getStockQuantity() + " sản phẩm trong kho."
					: "Sản phẩm hiện đang hết hàng.";
			String description = mentioned.getDescription() == null || mentioned.getDescription().isBlank()
					? "" : " " + mentioned.getDescription().trim();
			return mentioned.getName() + " có giá " + currency.format(mentioned.getPrice())
					+ " ₫. " + stock + description;
		}

		if (containsAny(question, "chào", "xin chào", "hello", "hi ", "alo")) {
			return "Xin chào! Mình là trợ lý ảo UTE Fashion. Bạn muốn hỏi về sản phẩm, giá hay chính sách cửa hàng?";
		}
		if (containsAny(question, "ship", "giao hàng", "vận chuyển", "phí giao")) {
			return "Phí và thời gian giao hàng tùy khu vực. Bạn cho mình biết tỉnh/thành nhận hàng để nhân viên tư vấn chính xác hơn nhé.";
		}
		if (containsAny(question, "đổi trả", "đổi hàng", "trả hàng", "hoàn tiền")) {
			return "Bạn giữ sản phẩm và hóa đơn để được hỗ trợ đổi trả. Hãy chọn “Chat với người bán” để nhân viên kiểm tra điều kiện cụ thể cho đơn hàng.";
		}
		if (containsAny(question, "thanh toán", "chuyển khoản", "tiền mặt", "payment")) {
			return "Để biết phương thức thanh toán đang áp dụng cho đơn hàng, bạn chọn “Chat với người bán” để được xác nhận nhé.";
		}
		if (containsAny(question, "sản phẩm", "mẫu nào", "gợi ý", "còn hàng", "giá", "bao nhiêu")) {
			String products = productRepository.findAll().stream()
					.filter(product -> product.getStatus() == ProductStatus.ACTIVE && product.getStockQuantity() > 0)
					.limit(4)
					.map(product -> product.getName() + " — " + currency.format(product.getPrice()) + " ₫")
					.collect(java.util.stream.Collectors.joining("\n• "));
			return products.isBlank()
					? "Hiện mình chưa tìm thấy sản phẩm còn hàng. Bạn chọn “Chat với người bán” để được hỗ trợ thêm nhé."
					: "Một số sản phẩm đang có:\n• " + products + "\n\nBạn nhập tên sản phẩm để xem giá và tình trạng kho nhé.";
		}
		return "Mình chưa hiểu rõ câu hỏi này. Bạn có thể hỏi về sản phẩm, giá, tình trạng kho hoặc chính sách giao hàng. Nếu cần tư vấn riêng, hãy chọn “Chat với người bán”.";
	}

	private boolean containsAny(String value, String... choices) {
		for (String choice : choices) if (value.contains(choice)) return true;
		return false;
	}
}
