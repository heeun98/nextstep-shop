package nextstep.domain.product;

import nextstep.domain.common.BusinessRuleException;

import java.util.List;
import java.util.stream.Collectors;

/** 존재하지 않는 상품 조회. 누락된 상품 id를 전부 담아 한 번에 알려준다. */
public class ProductNotFoundException extends BusinessRuleException {

    public ProductNotFoundException(List<Long> productIds) {
        super("존재하지 않는 상품입니다: " + productIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(", ")));
    }
}
