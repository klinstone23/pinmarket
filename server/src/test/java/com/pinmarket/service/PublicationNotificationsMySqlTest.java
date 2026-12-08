package com.pinmarket.service;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pinmarket.domain.*;
import com.pinmarket.dto.ApiDtos.ProductRequest;
import com.pinmarket.repository.*;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class PublicationNotificationsMySqlTest {

    private static String requiredEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Missing required environment variable: " + name
            );
        }
        return value;
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> requiredEnv("PINMARKET_TEST_DB_URL"));
        r.add("spring.datasource.username", () -> requiredEnv("PINMARKET_TEST_DB_USERNAME"));
        r.add("spring.datasource.password", () -> requiredEnv("PINMARKET_TEST_DB_PASSWORD"));

        r.add("app.jwt.secret", () -> "0123456789abcdef0123456789abcdef");
        r.add("app.cors.allowed-origins", () -> "http://localhost:5173");
        r.add("app.frontend-url", () -> "http://localhost:5173");
        r.add("app.admin.email", () -> "admin@example.test");
        r.add("app.minio.endpoint", () -> "http://127.0.0.1:9000");
        r.add("app.minio.access-key", () -> "test-access-key");
        r.add("app.minio.secret-key", () -> "test-secret-key-value");
        r.add("app.minio.bucket", () -> "pinmarket-test");
        r.add("app.minio.public-url", () -> "http://127.0.0.1:9000");
    }

    @MockitoBean
    MinioStorageService minio;

    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired CategoryRepository categories;
    @Autowired ProductService products;
    @Autowired NotificationRepository notifications;
    @Autowired PublicationEventRepository events;
    @Autowired NotificationService notificationService;
    @Autowired MockMvc mvc;

    User customer;
    User seller;
    User admin;
    Category category;

    @BeforeEach
    void setup() {
        notifications.deleteAll();
        events.deleteAll();
        users.deleteAll();

        customer = user("customer@example.test", "CUSTOMER");
        seller = user("seller@example.test", "SELLER");
        admin = user("admin@example.test", "ADMIN");
        category = categories.findByNameIgnoreCase("Fashion").orElseThrow();
    }

    private User user(String email, String role) {
        var u = new User(role, email, "hash");
        u.addRole(roles.findByName(role).orElseThrow());
        return users.saveAndFlush(u);
    }

    @Test
    void administratorPublicationNotifiesCustomersOnlyAndRepublishIsANewEvent() {
        var draft = products.create(
            seller.getId(),
            false,
            new ProductRequest("Handmade bag", "Made locally", 12000, "Fashion", false, List.of())
        );

        var published = products.update(
            admin.getId(),
            true,
            draft.id(),
            new ProductRequest(draft.name(), draft.description(), draft.price(), "Fashion", true, List.of())
        );

        assertThat(published.published()).isTrue();
        assertThat(notifications.countByUser_Id(customer.getId())).isEqualTo(1);
        assertThat(notifications.countByUser_Id(seller.getId())).isZero();
        assertThat(notifications.countByUser_Id(admin.getId())).isZero();

        products.update(
            admin.getId(),
            true,
            draft.id(),
            new ProductRequest("Edited bag", draft.description(), draft.price(), "Fashion", true, List.of())
        );
        assertThat(notifications.countByUser_Id(customer.getId())).isEqualTo(1);

        products.update(
            admin.getId(),
            true,
            draft.id(),
            new ProductRequest("Edited bag", draft.description(), draft.price(), "Fashion", false, List.of())
        );
        products.update(
            admin.getId(),
            true,
            draft.id(),
            new ProductRequest("Edited bag", draft.description(), draft.price(), "Fashion", true, List.of())
        );

        assertThat(events.countByProduct_Id(draft.id())).isEqualTo(2);
        assertThat(notifications.countByUser_Id(customer.getId())).isEqualTo(2);
    }

    @Test
    void sellerPublicationDoesNotTriggerAdministratorPublicationNotifications() {
        var p = products.create(
            seller.getId(),
            false,
            new ProductRequest("Seller item", "description", 2000, "Fashion", false, List.of())
        );

        products.update(
            seller.getId(),
            false,
            p.id(),
            new ProductRequest("Seller item", "description", 2000, "Fashion", true, List.of())
        );

        assertThat(notifications.count()).isZero();
    }

    @Test
    void notificationReadStateUpdatesUnreadCount() {
        products.create(
            admin.getId(),
            true,
            new ProductRequest("Admin item", "description", 3000, "Fashion", true, List.of())
        );

        var inbox = notificationService.list(customer.getId(), 1, 10);
        assertThat(inbox.unreadCount()).isEqualTo(1);

        notificationService.read(customer.getId(), inbox.items().get(0).id());
        assertThat(notificationService.unread(customer.getId())).isZero();
    }

    @Test
    void sellerCannotEditAnotherSellersProductAndCustomerCannotCreateProducts() {
        var p = products.create(
            seller.getId(),
            false,
            new ProductRequest("Owned item", "description", 2000, "Fashion", false, List.of())
        );

        var otherSeller = user("other-seller@example.test", "SELLER");

        assertThatThrownBy(() -> products.update(
            otherSeller.getId(),
            false,
            p.id(),
            new ProductRequest("Stolen edit", "description", 2000, "Fashion", false, List.of())
        )).isInstanceOf(org.springframework.security.access.AccessDeniedException.class);

        assertThatThrownBy(() -> products.create(
            customer.getId(),
            false,
            new ProductRequest("Nope", "description", 2000, "Fashion", false, List.of())
        )).isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }

    @Test
    void adminAndCustomerEndpointsEnforceServerRoles() throws Exception {
        mvc.perform(get("/api/admin/dashboard"))
            .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/admin/dashboard")
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                .user("customer").roles("CUSTOMER")))
            .andExpect(status().isForbidden());

        mvc.perform(get("/api/admin/dashboard")
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                .user("admin").roles("ADMIN")))
            .andExpect(status().isOk());

        mvc.perform(get("/api/notifications/unread-count")
            .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors
                .user("seller").roles("SELLER")))
            .andExpect(status().isForbidden());
    }
}
