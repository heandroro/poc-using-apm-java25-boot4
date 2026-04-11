package br.com.suaempresa.grafica.adapter.in.web.catalog;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.application.catalog.usecase.AddCatalogItemMaterialUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class CatalogItemMaterialControllerWebMvcTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc;

    @Mock
    private AddCatalogItemMaterialUseCase addCatalogItemMaterialUseCase;

    @Mock
    private ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase;

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new CatalogItemMaterialController(
                        addCatalogItemMaterialUseCase,
                        listCatalogItemMaterialsUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_create_catalog_item_material_when_payload_is_valid() throws Exception {
        var catalogItemId = UUID.randomUUID();
        var compositionId = UUID.randomUUID();
        var materialId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var composition = new CatalogItemMaterialView(
                compositionId,
                catalogItemId,
                materialId,
                "PAP-001",
                "Papel Couche",
                "SHEET",
                new BigDecimal("1.500"),
                now);
        given(addCatalogItemMaterialUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(composition);

        var payload = objectMapper.writeValueAsString(new CatalogItemMaterialController.AddCatalogItemMaterialRequest(
                materialId,
                new BigDecimal("1.500")));

        mockMvc.perform(post("/api/catalog-items/{catalogItemId}/materials", catalogItemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/catalog-items/" + catalogItemId + "/materials/" + compositionId))
                .andExpect(jsonPath("$.materialName").value("Papel Couche"))
                .andExpect(jsonPath("$.defaultQuantity").value(1.500));
    }

    @Test
    void should_return_problem_detail_when_material_composition_is_not_found() throws Exception {
        var catalogItemId = UUID.randomUUID();
        given(listCatalogItemMaterialsUseCase.execute(catalogItemId))
                .willThrow(new java.util.NoSuchElementException("catalog item not found"));

        mockMvc.perform(get("/api/catalog-items/{catalogItemId}/materials", catalogItemId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("catalog item not found"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/404"));
    }

    @Test
    void should_return_problem_detail_when_payload_is_invalid() throws Exception {
        var catalogItemId = UUID.randomUUID();
        var payload = objectMapper.writeValueAsString(new CatalogItemMaterialController.AddCatalogItemMaterialRequest(
                null,
                new BigDecimal("0.000")));

        mockMvc.perform(post("/api/catalog-items/{catalogItemId}/materials", catalogItemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(anyOf(
                        is("materialId must not be null"),
                        is("defaultQuantity must be greater than or equal to 0.001"))))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}