package nextstep.infrastructure.product;

import lombok.RequiredArgsConstructor;
import nextstep.domain.product.Product;
import nextstep.domain.product.ProductRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/** ProductRepository 포트의 JPA 구현. 도메인 모델과 영속성 모델을 오가며 변환한다. */
@Repository
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository productJpaRepository;

    @Override
    public List<Product> findAllByIdIn(List<Long> ids) {
        return productJpaRepository.findAllByIdIn(ids).stream()
                .map(ProductEntity::toDomain)
                .toList();
    }

    @Override
    public List<Product> findAll() {
        return productJpaRepository.findAll().stream()
                .map(ProductEntity::toDomain)
                .toList();
    }

    @Override
    public Product save(Product product) {
        return productJpaRepository.save(ProductEntity.from(product)).toDomain();
    }
}
