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
import br.com.suaempresa.grafica.application.catalog.usecase.ActivateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.AddCatalogItemMaterialUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.CreateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.DeactivateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemsUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.UpdateCatalogItemUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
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
class CatalogItemControllerWebMvcTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc;

    @Mock
    private CreateCatalogItemUseCase createCatalogItemUseCase;

    @Mock
    private GetCatalogItemUseCase getCatalogItemUseCase;

    @Mock
    private ListCatalogItemsUseCase listCatalogItemsUseCase;

    @Mock
    private UpdateCatalogItemUseCase updateCatalogItemUseCase;

    @Mock
    private ActivateCatalogItemUseCase activateCatalogItemUseCase;

    @Mock
    private DeactivateCatalogItemUseCase deactivateCatalogItemUseCase;

    @Mock
    private AddCatalogItemMaterialUseCase addCatalogItemMaterialUseCase;

    @Mock
    private ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase;

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new CatalogItemController(
                        createCatalogItemUseCase,
                        getCatalogItemUseCase,
                        listCatalogItemsUseCase,
                        updateCatalogItemUseCase,
                        activateCatalogItemUseCase,
                        deactivateCatalogItemUseCase,
                        addCatalogItemMaterialUseCase,
                        listCatalogItemMaterialsUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_create_catalog_item_when_payload_is_valid() throws Exception {
        var catalogItemId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var catalogItem = CatalogItem.create(
                catalogItemId,
                CatalogItemType.PRODUCT,
                "SKU-001",
                "Cartao de Visita",
                "Impressao offset",
                "UN",
                new BigDecimal("29.90"),
                2,
                now);
        given(createCatalogItemUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(catalogItem);

        var payload = objectMapper.writeValueAsString(new CatalogItemController.CreateCatalogItemRequest(
                CatalogItemType.PRODUCT,
                "SKU-001",
                "Cartao de Visita",
                "Impressao offset",
                "UN",
                new BigDecimal("29.90"),
                2));

        mockMvc.perform(post("/api/catalog-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/catalog-items/" + catalogItemId))
                .andExpect(jsonPath("$.id").value(catalogItemId.toString()))
                .andExpect(jsonPath("$.name").value("Cartao de Visita"))
                .andExpect(jsonPath("$.basePrice").value(29.90));
    }

    @Test
    void should_return_problem_detail_when_catalog_item_is_not_found() throws Exception {
        var catalogItemId = UUID.randomUUID();
        given(getCatalogItemUseCase.execute(catalogItemId))
                .willThrow(new java.util.NoSuchElementException("catalog item not found"));

        mockMvc.perform(get("/api/catalog-items/{catalogItemId}", catalogItemId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("catalog item not found"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/404"));
    }

    @Test
    void should_return_problem_detail_when_payload_is_invalid() throws Exception {
        var payload = objectMapper.writeValueAsString(new CatalogItemController.CreateCatalogItemRequest(
                null,
                "SKU-001",
                "",
                "Impressao offset",
                "",
                new BigDecimal("-1.00"),
                -1));

        mockMvc.perform(post("/api/catalog-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(anyOf(
                        is("basePrice must be greater than or equal to 0.00"),
                        is("name must not be blank"),
                        is("productionLeadDays must be greater than or equal to 0"),
                        is("type must not be null"),
                        is("unit must not be blank"))))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}