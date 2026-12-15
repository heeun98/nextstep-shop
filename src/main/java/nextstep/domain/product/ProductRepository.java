package nextstep.domain.product;

import java.util.List;

/** 상품 저장소 포트. 구현은 infrastructure가 담당한다. */
public interface ProductRepository {

    List<Product> findAllByIdIn(List<Long> ids);

    List<Product> findAll();

    Product save(Product product);
}
