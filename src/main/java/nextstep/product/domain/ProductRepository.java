package nextstep.product.domain;

import java.util.List;

/** 도메인이 소유한 상품 저장소 포트. 구현은 infra의 Spring Data JPA 어댑터가 제공한다. */
public interface ProductRepository {

    List<Product> findAllByIdIn(List<Long> ids);

    List<Product> findAll();

    Product save(Product product);
}
