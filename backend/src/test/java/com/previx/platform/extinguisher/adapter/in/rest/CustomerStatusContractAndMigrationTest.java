package com.previx.platform.extinguisher.adapter.in.rest;

import static org.junit.jupiter.api.Assertions.*;

import com.previx.platform.extinguisher.application.dto.MvpData.CustomerView;
import com.previx.platform.extinguisher.application.port.in.MvpUseCases;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.CustomerJpaEntity;
import com.previx.platform.extinguisher.adapter.out.persistence.entity.ServiceProviderJpaEntity;
import jakarta.validation.constraints.NotNull;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.SessionFactory;
import org.springframework.web.bind.annotation.PatchMapping;

class CustomerStatusContractAndMigrationTest {
    @Test
    void existingH2CustomerDefaultsActiveWhenTheSchemaAddsTheEntityColumn() throws Exception {
        String url = "jdbc:h2:mem:customer-migration-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        try (var connection = DriverManager.getConnection(url, "sa", "");
             Statement statement = connection.createStatement()) {
            statement.execute("create table service_providers (id bigint primary key, name varchar(180) not null)");
            statement.execute("insert into service_providers (id,name) values (1,'Prestadora legada')");
            statement.execute("create table customers (id bigint primary key, company_name varchar(180) not null, provider_id bigint not null)");
            statement.execute("insert into customers (id, company_name, provider_id) values (1, 'Cliente legado', 1)");
        }

        var activeColumn = CustomerJpaEntity.class.getDeclaredField("active")
                .getAnnotation(jakarta.persistence.Column.class);
        assertNotNull(activeColumn);
        assertFalse(activeColumn.nullable());
        assertEquals("boolean default true", activeColumn.columnDefinition());
        assertTrue(new CustomerJpaEntity().isActive());

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.url", url)
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.connection.password", "")
                .applySetting("hibernate.hbm2ddl.auto", "update")
                .applySetting("hibernate.physical_naming_strategy", "org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy")
                .build();
        try (SessionFactory ignored = new MetadataSources(registry)
                .addAnnotatedClass(CustomerJpaEntity.class)
                .addAnnotatedClass(ServiceProviderJpaEntity.class)
                .buildMetadata()
                .buildSessionFactory()) {
            // Building the SessionFactory applies Hibernate's real schema update to the legacy H2 table.
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }

        try (var connection = DriverManager.getConnection(url, "sa", "");
             Statement statement = connection.createStatement()) {
            try (ResultSet result = statement.executeQuery("select active from customers where id = 1")) {
                assertTrue(result.next(), "pre-existing row must remain after adding active");
                assertTrue(result.getBoolean(1), "pre-existing customers must migrate as active");
                assertFalse(result.next());
            }
        }
    }

    @Test
    void patchStatusRouteRequiresActiveAndDelegatesTheRequestedState() throws Exception {
        Method endpoint = ExtinguisherApiController.class.getDeclaredMethod(
                "setCustomerActive", long.class, ApiDtos.CustomerStatusRequest.class);
        PatchMapping mapping = endpoint.getAnnotation(PatchMapping.class);
        assertNotNull(mapping);
        assertArrayEquals(new String[]{"/customers/{id}/status"}, mapping.value());

        Field activeField = ApiDtos.CustomerStatusRequest.class.getDeclaredField("active");
        assertNotNull(activeField.getAnnotation(NotNull.class), "PATCH active body property must be required");

        CustomerView response = new CustomerView(42L, "Cliente", null, null, null, null, null, false);
        AtomicReference<Long> delegatedId = new AtomicReference<>();
        AtomicReference<Boolean> delegatedState = new AtomicReference<>();
        MvpUseCases useCases = (MvpUseCases) Proxy.newProxyInstance(MvpUseCases.class.getClassLoader(),
                new Class<?>[]{MvpUseCases.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("setCustomerActive")) {
                        delegatedId.set((Long) arguments[0]);
                        delegatedState.set((Boolean) arguments[1]);
                        return response;
                    }
                    throw new UnsupportedOperationException("Unexpected use case call: " + method.getName());
                });
        CustomerView actual = new ExtinguisherApiController(useCases, null)
                .setCustomerActive(42L, new ApiDtos.CustomerStatusRequest(false));
        assertSame(response, actual);
        assertEquals(42L, delegatedId.get());
        assertEquals(false, delegatedState.get());
    }
}
