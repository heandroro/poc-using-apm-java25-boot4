package br.com.suaempresa.grafica.application.catalog.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.catalog.dto.CreateCatalogItemCommand;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateCatalogItemUseCaseTest {

  @Mock private CatalogItemRepository catalogItemRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_create_catalog_item_when_sku_is_unique() {
    given(catalogItemRepository.findBySku("SKU-1")).willReturn(Optional.empty());
    given(catalogItemRepository.save(any(CatalogItem.class))).willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateCatalogItemCommand(
            CatalogItemType.PRODUCT, "SKU-1", "Banner", "Desc", "un", new BigDecimal("10.00"), 2);
    var useCase = new CreateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.sku()).isEqualTo("SKU-1");
  }

  @Test
  void should_throw_when_sku_already_exists() {
    var existing =
        CatalogItem.create(
            java.util.UUID.randomUUID(),
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            java.time.OffsetDateTime.now());
    given(catalogItemRepository.findBySku("SKU-1")).willReturn(Optional.of(existing));
    var command =
        new CreateCatalogItemCommand(
            CatalogItemType.PRODUCT, "SKU-1", "Banner", "Desc", "un", new BigDecimal("10.00"), 2);
    var useCase = new CreateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("catalog item sku already exists");
  }

  @Test
  void should_create_catalog_item_without_lookup_when_sku_is_blank() {
    given(catalogItemRepository.save(any(CatalogItem.class))).willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateCatalogItemCommand(
            CatalogItemType.PRODUCT, " ", "Banner", "Desc", "un", new BigDecimal("10.00"), 2);
    var useCase = new CreateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.sku()).isNull();
  }
}
