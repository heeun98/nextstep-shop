package nextstep.product.application;

/** 구매 요청 한 줄 — 어떤 상품을 몇 개. */
public record PurchaseItem(Long productId, int quantity) {
}
