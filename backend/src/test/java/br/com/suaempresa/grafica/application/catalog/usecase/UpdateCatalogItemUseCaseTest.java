package br.com.suaempresa.grafica.application.catalog.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.application.catalog.dto.UpdateCatalogItemCommand;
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
class UpdateCatalogItemUseCaseTest {

  @Mock private CatalogItemRepository catalogItemRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_update_catalog_item_when_valid() {
    var catalogItemId = UUID.randomUUID();
    var existing =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            OffsetDateTime.now(FIXED_CLOCK));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(existing));
    given(catalogItemRepository.findBySku("SKU-2")).willReturn(Optional.empty());
    given(catalogItemRepository.update(any(CatalogItem.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new UpdateCatalogItemCommand(
            catalogItemId,
            CatalogItemType.SERVICE,
            "SKU-2",
            "Instalação",
            "Desc2",
            "svc",
            new BigDecimal("25.00"),
            1);
    var useCase = new UpdateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.sku()).isEqualTo("SKU-2");
    assertThat(result.type()).isEqualTo(CatalogItemType.SERVICE);
  }

  @Test
  void should_throw_when_catalog_item_not_found() {
    var catalogItemId = UUID.randomUUID();
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.empty());
    var command =
        new UpdateCatalogItemCommand(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2);
    var useCase = new UpdateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("catalog item not found");
  }

  @Test
  void should_throw_when_sku_belongs_to_another_catalog_item() {
    var catalogItemId = UUID.randomUUID();
    var existing =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            OffsetDateTime.now(FIXED_CLOCK));
    var other =
        CatalogItem.create(
            UUID.randomUUID(),
            CatalogItemType.PRODUCT,
            "SKU-2",
            "Outro",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            OffsetDateTime.now(FIXED_CLOCK));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(existing));
    given(catalogItemRepository.findBySku("SKU-2")).willReturn(Optional.of(other));
    var command =
        new UpdateCatalogItemCommand(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-2",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2);
    var useCase = new UpdateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("catalog item sku already exists");
  }

  @Test
  void should_update_without_lookup_when_sku_is_blank() {
    var catalogItemId = UUID.randomUUID();
    var existing =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            OffsetDateTime.now(FIXED_CLOCK));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(existing));
    given(catalogItemRepository.update(any(CatalogItem.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new UpdateCatalogItemCommand(
            catalogItemId,
            CatalogItemType.PRODUCT,
            " ",
            "Banner 2",
            "Desc",
            "un",
            new BigDecimal("11.00"),
            3);
    var useCase = new UpdateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.name()).isEqualTo("Banner 2");
  }

  @Test
  void should_allow_same_sku_when_it_belongs_to_the_same_catalog_item() {
    var catalogItemId = UUID.randomUUID();
    var existing =
        CatalogItem.create(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner",
            "Desc",
            "un",
            new BigDecimal("10.00"),
            2,
            OffsetDateTime.now(FIXED_CLOCK));
    given(catalogItemRepository.findById(catalogItemId)).willReturn(Optional.of(existing));
    given(catalogItemRepository.findBySku("SKU-1")).willReturn(Optional.of(existing));
    given(catalogItemRepository.update(any(CatalogItem.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new UpdateCatalogItemCommand(
            catalogItemId,
            CatalogItemType.PRODUCT,
            "SKU-1",
            "Banner 2",
            "Desc",
            "un",
            new BigDecimal("11.00"),
            3);
    var useCase = new UpdateCatalogItemUseCase(catalogItemRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.name()).isEqualTo("Banner 2");
  }
}
