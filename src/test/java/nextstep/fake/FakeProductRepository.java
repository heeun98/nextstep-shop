package nextstep.fake;

import nextstep.product.domain.Product;
import nextstep.product.domain.ProductRepository;

import java.util.ArrayList;
import java.util.List;

public class FakeProductRepository extends FakeRepository<Product> implements ProductRepository {

    /** 실제 리포지토리처럼 없는 id는 결과에서 빠진다. */
    @Override
    public List<Product> findAllByIdIn(List<Long> ids) {
        List<Product> products = new ArrayList<>();
        for (Long id : ids) {
            Product product = store.get(id);
            if (product != null) {
                products.add(product);
            }
        }
        return products;
    }

    @Override
    public List<Product> findAll() {
        return all();
    }

    @Override
    public Product save(Product product) {
        return saveWithId(product);
    }
}
