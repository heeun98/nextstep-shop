package nextstep.infrastructure.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {

    List<ProductEntity> findAllByIdIn(List<Long> ids);
}
