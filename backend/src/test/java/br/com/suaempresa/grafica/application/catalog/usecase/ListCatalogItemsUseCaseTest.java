package br.com.suaempresa.grafica.application.catalog.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListCatalogItemsUseCaseTest {

  @Mock private CatalogItemRepository catalogItemRepository;

  @Test
  void should_return_all_catalog_items() {
    var catalogItem =
        CatalogItem.create(
            UUID.randomUUID(),
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            OffsetDateTime.now());
    given(catalogItemRepository.findAll()).willReturn(List.of(catalogItem));
    var useCase = new ListCatalogItemsUseCase(catalogItemRepository);

    var result = useCase.execute();

    assertThat(result).hasSize(1);
  }

  @Test
  void should_return_empty_list_when_no_catalog_items() {
    given(catalogItemRepository.findAll()).willReturn(List.of());
    var useCase = new ListCatalogItemsUseCase(catalogItemRepository);

    var result = useCase.execute();

    assertThat(result).isEmpty();
  }
}
