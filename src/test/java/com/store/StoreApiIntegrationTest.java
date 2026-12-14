package com.store;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class StoreApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void seedDataAndComputedCategoryStatsAreReturned() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].name", is("Laptops")))
                .andExpect(jsonPath("$[0].productCount", is(1)))
                .andExpect(jsonPath("$[0].totalStockValue", is(192000)))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].name", is("Accessories")))
                .andExpect(jsonPath("$[1].productCount", is(1)))
                .andExpect(jsonPath("$[1].totalStockValue", is(34000)));

        mockMvc.perform(get("/api/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productCount", is(1)))
                .andExpect(jsonPath("$.totalStockValue", is(192000)));
    }

    @Test
    void categoryCrudValidationDuplicatesAndInUseDelete() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name", notNullValue()));

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"laptops\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Monitors\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/categories/3"))
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.name", is("Monitors")))
                .andExpect(jsonPath("$.productCount", is(0)))
                .andExpect(jsonPath("$.totalStockValue", is(0)));

        mockMvc.perform(put("/api/categories/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Gaming Monitors\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Gaming Monitors")));

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/categories/3"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/categories/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void supplierCrudValidationDuplicatesAndInUseDelete() throws Exception {
        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"city\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name", notNullValue()))
                .andExpect(jsonPath("$.fields.city", notNullValue()));

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"delta computers\",\"phone\":\"0100000000\",\"city\":\"Alexandria\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Tech Hub\",\"phone\":\"01012345678\",\"city\":\"Giza\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/suppliers/3"))
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.city", is("Giza")));

        mockMvc.perform(put("/api/suppliers/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Tech Hub Egypt\",\"phone\":\"01099999999\",\"city\":\"Cairo\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Tech Hub Egypt")))
                .andExpect(jsonPath("$.city", is("Cairo")));

        mockMvc.perform(delete("/api/suppliers/1"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/suppliers/3"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/suppliers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void productCrudValidationForeignKeysAndPriceRule() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"price\":0,\"stock\":-1,\"categoryId\":null,\"supplierId\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name", notNullValue()))
                .andExpect(jsonPath("$.fields.price", notNullValue()))
                .andExpect(jsonPath("$.fields.stock", notNullValue()))
                .andExpect(jsonPath("$.fields.categoryId", notNullValue()))
                .andExpect(jsonPath("$.fields.supplierId", notNullValue()));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mouse\",\"price\":500,\"stock\":10,\"categoryId\":99,\"supplierId\":1}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mouse\",\"price\":500,\"stock\":10,\"categoryId\":2,\"supplierId\":99}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"usb-c hub\",\"price\":500,\"stock\":10,\"categoryId\":2,\"supplierId\":2}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Logitech MX Master\",\"price\":4000,\"stock\":5,\"categoryId\":2,\"supplierId\":2}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/products/3"))
                .andExpect(jsonPath("$.categoryName", is("Accessories")))
                .andExpect(jsonPath("$.supplierName", is("Nile Tech")));

        // Price increase > 50% (4000 -> 6001) should fail with 409
        mockMvc.perform(put("/api/products/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Logitech MX Master\",\"price\":6001,\"stock\":5,\"categoryId\":2,\"supplierId\":2}"))
                .andExpect(status().isConflict());

        // Price decrease > 50% (4000 -> 1999) should fail with 409
        mockMvc.perform(put("/api/products/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Logitech MX Master\",\"price\":1999,\"stock\":5,\"categoryId\":2,\"supplierId\":2}"))
                .andExpect(status().isConflict());

        // Price change of exactly +50% (4000 -> 6000) is allowed
        mockMvc.perform(put("/api/products/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Logitech MX Master 3S\",\"price\":6000,\"stock\":5,\"categoryId\":2,\"supplierId\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price", is(6000)));

        // Category 2 now has USB-C hub (850*40=34000) + MX Master 3S (6000*5=30000) = 64000
        mockMvc.perform(get("/api/categories/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productCount", is(2)))
                .andExpect(jsonPath("$.totalStockValue", is(64000)));

        mockMvc.perform(delete("/api/products/3"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/3"))
                .andExpect(status().isNotFound());
    }

    @Test
    void sellRestockAndFilterEndpointsWork() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Lenovo IdeaPad 5")));

        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/suppliers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Delta Computers")));

        mockMvc.perform(get("/api/products/abc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/products/1/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.quantity", notNullValue()));

        mockMvc.perform(post("/api/products/1/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":1001}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.quantity", notNullValue()));

        // Product 1 has stock 6 -> selling 7 returns 409
        mockMvc.perform(post("/api/products/1/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":7}"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/products/1/sell")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(4)));

        mockMvc.perform(post("/api/products/1/restock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(9)));

        // Stock 0 is allowed on create, and optional phone on supplier
        mockMvc.perform(post("/api/suppliers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alex Tech\",\"city\":\"Alexandria\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"HDMI Cable\",\"price\":150,\"stock\":0,\"categoryId\":2,\"supplierId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stock", is(0)));

        // Duplicate name on PUT returns 409
        mockMvc.perform(put("/api/products/3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"USB-C hub\",\"price\":150,\"stock\":0,\"categoryId\":2,\"supplierId\":3}"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/products/99"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/categories/1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Lenovo IdeaPad 5")));

        mockMvc.perform(get("/api/suppliers/2/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("USB-C hub")));

        mockMvc.perform(get("/api/categories/99/products"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/suppliers/99/products"))
                .andExpect(status().isNotFound());
    }
}
