package nextstep.infrastructure.product;

import nextstep.domain.product.Product;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface ProductRepository extends Repository<Product, Long> {

    Product findById(Long id);

    List<Product> findAllByIdIn(List<Long> ids);

    List<Product> findAll();

    Product save(Product product);
}
