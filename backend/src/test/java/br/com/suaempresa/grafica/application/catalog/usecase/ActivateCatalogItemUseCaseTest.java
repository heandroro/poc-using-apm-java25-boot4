package br.com.suaempresa.grafica.application.catalog.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActivateCatalogItemUseCaseTest {

  @Mock private CatalogItemRepository catalogItemRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_activate_catalog_item() {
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
            OffsetDateTime.now(FIXED_CLOCK));
    catalogItem = catalogItem.deactivate(OffsetDateTime.now(FIXED_CLOCK));
    given(catalogItemRepository.findById(catalogItem.id())).willReturn(Optional.of(catalogItem));
    given(catalogItemRepository.update(any(CatalogItem.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var useCase = new ActivateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    var result = useCase.execute(catalogItem.id());

    assertThat(result.active()).isTrue();
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var catalogItemId = UUID.randomUUID();
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var useCase = new ActivateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(catalogItemId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }
}
