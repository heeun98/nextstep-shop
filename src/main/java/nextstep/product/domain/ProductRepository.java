package nextstep.product.domain;

import org.springframework.data.repository.Repository;

import java.util.List;

/** 상품 저장소. 필요한 메서드만 선언하고 구현은 Spring Data JPA가 만든다. */
public interface ProductRepository extends Repository<Product, Long> {

    List<Product> findAllByIdIn(List<Long> ids);

    List<Product> findAll();

    Product save(Product product);
}
