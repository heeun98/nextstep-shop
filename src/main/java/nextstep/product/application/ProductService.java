package nextstep.product.application;

import nextstep.product.domain.Product;
import nextstep.product.domain.ProductNotFoundException;
import nextstep.product.domain.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Long register(String name, int price, int stock) {
        return productRepository.save(new Product(name, price, stock)).getId();
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    /**
     * 상품들을 구매한다 — 재고를 차감하고 구매한 상품들을 요청 순서대로 돌려준다.
     * 없는 상품이 하나라도 있으면 누락된 id 전부를 담아 예외를 던진다.
     */
    @Transactional
    public List<Product> purchaseAll(List<PurchaseItem> items) {
        Map<Long, Product> products = readAllByIds(items.stream().map(PurchaseItem::productId).toList());
        List<Product> purchased = new ArrayList<>();
        for (PurchaseItem item : items) {
            Product product = products.get(item.productId());
            product.decreaseStock(item.quantity());     // 영속 상태라 변경감지로 저장된다
            purchased.add(product);
        }
        return purchased;
    }

    private Map<Long, Product> readAllByIds(List<Long> ids) {
        Map<Long, Product> products = productRepository.findAllByIdIn(ids).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<Long> missingIds = ids.stream()
                .distinct()
                .filter(id -> !products.containsKey(id))
                .toList();
        if (!missingIds.isEmpty()) {
            throw new ProductNotFoundException(missingIds);
        }
        return products;
    }
}
