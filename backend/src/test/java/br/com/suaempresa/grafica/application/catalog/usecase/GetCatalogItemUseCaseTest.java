package br.com.suaempresa.grafica.application.catalog.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetCatalogItemUseCaseTest {

  @Mock private CatalogItemRepository catalogItemRepository;

  @Test
  void should_return_catalog_item_when_found() {
    var catalogItemId = UUID.randomUUID();
    var catalogItem =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            OffsetDateTime.now());
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(catalogItem));
    var useCase = new GetCatalogItemUseCase(catalogItemRepository);

    var result = useCase.execute(catalogItemId);

    assertThat(result.id()).isEqualTo(catalogItemId);
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var catalogItemId = UUID.randomUUID();
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var useCase = new GetCatalogItemUseCase(catalogItemRepository);

    assertThatThrownBy(() -> useCase.execute(catalogItemId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }
}
