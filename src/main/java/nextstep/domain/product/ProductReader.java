package nextstep.domain.product;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 상품 조회 구현체. 부재 처리 규칙(없으면 예외)을 한곳에 소유한다. */
@Component
@RequiredArgsConstructor
public class ProductReader {

    private final ProductRepository productRepository;

    /** id로 상품들을 조회한다. 하나라도 없으면 누락된 id 전부를 담아 예외를 던진다. */
    public Map<Long, Product> readAllByIds(List<Long> ids) {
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
