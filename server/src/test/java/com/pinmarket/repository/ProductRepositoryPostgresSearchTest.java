package com.pinmarket.repository;

import com.pinmarket.domain.Category;
import com.pinmarket.domain.Product;
import com.pinmarket.domain.Role;
import com.pinmarket.domain.SellerProfile;
import com.pinmarket.domain.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfEnvironmentVariable(named = "PINMARKET_POSTGRES_TEST", matches = "true")
@DataJpaTest(properties = {
    "spring.datasource.url=jdbc:postgresql://127.0.0.1:5433/pinmarket_search_validation",
    "spring.datasource.driver-class-name=org.postgresql.Driver",
    "spring.datasource.username=postgres",
    "spring.datasource.password=${POSTGRES_TEST_PASSWORD}",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductRepositoryPostgresSearchTest {

    @Autowired
    private ProductRepository products;

    @Autowired
    private EntityManager entityManager;

    private void insertSampleProduct() {
        Role role = new Role("SELLER");
        entityManager.persist(role);

        User owner = new User("Test Seller", "seller@example.test", "test-password");
        owner.addRole(role);
        owner.setSeller(new SellerProfile("Camera Shop", "+237600000000"));
        entityManager.persist(owner);

        Category category = new Category("electronics");
        entityManager.persist(category);

        Product product = new Product(
            "Digital Camera",
            "A compact camera for testing product search",
            125000,
            owner,
            category
        );
        product.setPublished(true);
        entityManager.persist(product);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void searchWorksWhenKeywordIsNull() {
        insertSampleProduct();

        Page<Product> result = products.search(
            true, null, null, null, PageRequest.of(0, 10)
        );

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Digital Camera");
    }

    @Test
    void searchWorksWithKeyword() {
        insertSampleProduct();

        Page<Product> result = products.search(
            true, null, null, "camera", PageRequest.of(0, 10)
        );

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Digital Camera");
    }

    @Test
    void searchWorksWithCategory() {
        insertSampleProduct();

        Page<Product> result = products.search(
            true, null, "electronics", null, PageRequest.of(0, 10)
        );

        assertThat(result.getTotalElements()).isEqualTo(1);
    }
}
